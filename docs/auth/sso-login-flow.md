# SSO 로그인 흐름

> [README](../../README.md#sso-로그인)의 SSO 요약을 자세히 풀어 쓴 문서입니다.

SSO 로그인은 **브라우저가 콜백 URL을 호출하고, 백엔드가 받은 SSO 토큰을 Gateway에서 검증하는 방식**입니다. SSO 토큰 자체를 우리 서비스 API 인증에 계속 사용하지 않고, 검증이 끝난 뒤 우리 백엔드가 발급한 JWT 쿠키로 교체합니다.

```mermaid
sequenceDiagram
    participant U as 사용자 브라우저
    participant B as eco-knock 중앙 백엔드
    participant S as Econovation SSO
    participant G as Gateway
    participant D as DB·Redis

    U->>B: GET /sso/login?redirect=최종_이동_주소
    B->>B: redirect 허용 목록 검증
    B->>U: redirect 쿠키 저장
    B-->>U: 302 SSO 로그인 페이지 이동<br/>client-id + client-type=app

    U->>S: SSO 로그인
    S-->>U: 302 /sso/callback?accessToken=SSO_ACCESS_TOKEN
    U->>B: GET /sso/callback?accessToken=...

    B->>G: POST /api/eco-knock<br/>Authorization: Bearer SSO_ACCESS_TOKEN
    G->>G: SSO access token 검증
    G->>B: POST /sso/passport<br/>X-User-Passport: Base64 Passport
    B->>B: Passport 해석·구조·만료 검증
    B-->>G: 해석·검증된 Passport 회원 정보 응답
    G-->>B: upstream Passport 회원 정보 응답 전달

    B->>D: ssoMemberId로 회원 조회 또는 생성
    B->>D: refresh token jti 저장
    B-->>U: accessToken·refreshToken HttpOnly 쿠키 발급<br/>redirect 쿠키 삭제 후 최종 주소로 302
    U->>B: 이후 API 요청에 accessToken 쿠키 포함
```

## 단계별로 이해하기

1. 프론트엔드는 백엔드의 `/sso/login?redirect=...`을 호출합니다. `redirect`는 로그인 완료 후 돌아갈 프론트 주소입니다.
2. 백엔드는 redirect 주소가 허용 목록에 있는지 확인한 뒤, 잠시 쿠키에 저장합니다. 허용되지 않은 주소면 SSO 페이지로 보내지 않고 `400`을 반환합니다.
3. 백엔드는 SSO 로그인 화면으로 이동시키면서 `client-type=app`을 사용합니다.
4. 사용자가 SSO에서 로그인하면 SSO 서버가 **사용자의 브라우저**를 백엔드의 `/sso/callback`으로 다시 보냅니다. 따라서 callback은 서버가 서버를 직접 호출하는 것이 아니라 브라우저가 백엔드에 보내는 `GET` 요청입니다.
5. 백엔드는 callback query의 SSO `accessToken`을 Gateway에 `Authorization: Bearer` 헤더로 전달합니다.
6. Gateway는 SSO 토큰을 검증하고, 검증된 회원 정보를 `X-User-Passport` 헤더로 내부 `/sso/passport` upstream에 전달합니다.
7. 백엔드는 Passport에서 회원 정보를 읽어 프로젝트 DB의 `ssoMemberId` 기준으로 회원을 조회하거나 생성합니다. Passport의 `roles`는 프로젝트의 `Member.role`로 변환하지 않습니다.
8. 백엔드는 SSO 토큰이 아닌 프로젝트 자체의 access/refresh JWT를 발급하고 HttpOnly 쿠키로 브라우저에 내려줍니다.
9. 백엔드는 처음 저장해 둔 redirect 쿠키를 삭제하고 프론트를 최종 주소로 `302` 이동시킵니다.
10. 이후 프론트는 `credentials: 'include'`로 요청하고, 브라우저가 프로젝트 JWT 쿠키를 자동으로 전송합니다.

## Q. 왜 SSO callback을 백엔드에 두나요?
프론트가 SSO access token을 직접 저장하거나 Gateway에 전달하지 않게 하려고입니다.
프론트는 /sso/login?redirect=...으로 브라우저를 이동시키기만 하면 됩니다. 로그인 완료 후 브라우저가 백엔드 callback을 호출하면, 백엔드가 SSO 토큰 검증, 회원 조회·생성, 프로젝트 JWT HttpOnly 쿠키 발급, 최종 redirect까지 처리합니다.
그래서 CSR·관리자 SSR 모두 같은 로그인 흐름을 사용하고, 프론트는 로그인 후 credentials: 'include'로 프로젝트 API만 호출하면 됩니다.

## 토큰별 역할

| 값 | 발급 주체 | 사용 위치 | 애플리케이션이 별도로 저장하는가? |
| --- | --- | --- | --- |
| SSO `accessToken` | Econovation SSO | callback에서 Gateway 검증 요청 | 저장하지 않음. callback URL에 잠시 포함 |
| `X-User-Passport` | Gateway | `/sso/passport` 내부 upstream 요청 | 저장하지 않음 |
| 프로젝트 `accessToken` | eco-knock 백엔드 | 이후 프로젝트 API 인증 | HttpOnly 쿠키 |
| 프로젝트 `refreshToken` | eco-knock 백엔드 | access token 재발급 | HttpOnly 쿠키 |

- `/sso/passport`는 Gateway upstream 전용 경로입니다. Gateway를 우회한 직접 접근은 네트워크 또는 프록시에서 차단해야 합니다.
- callback URL에는 SSO access token이 잠시 포함되므로 callback 응답은 `Referrer-Policy: no-referrer`를 설정합니다.
- callback의 SSO `refreshToken`과 `accessExpiredTime`은 사용하거나 저장하지 않습니다.
- SSO 인증이 실패하거나 Passport가 만료·손상되면 내부 access/refresh 쿠키를 발급하지 않고 오류를 반환합니다.
