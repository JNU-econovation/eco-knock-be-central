package jnu.econovation.ecoknockbecentral.storage.exception

import jnu.econovation.ecoknockbecentral.common.exception.client.ClientException
import jnu.econovation.ecoknockbecentral.common.exception.constants.ErrorCode

class BadImageContentTypeException : ClientException(ErrorCode.BAD_IMAGE_CONTENT_TYPE)
