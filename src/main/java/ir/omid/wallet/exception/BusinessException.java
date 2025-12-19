package ir.omid.wallet.exception;

import org.springframework.http.HttpStatusCode;

public class BusinessException extends RuntimeException {
    private final HttpStatusCode httpStatusCode;

    public BusinessException(HttpStatusCode httpStatusCode) {
        this.httpStatusCode = httpStatusCode;
    }

    public BusinessException(String message, HttpStatusCode httpStatusCode) {
        super(message);
        this.httpStatusCode = httpStatusCode;
    }

    public BusinessException(String message, Throwable cause, HttpStatusCode httpStatusCode) {
        super(message, cause);
        this.httpStatusCode = httpStatusCode;
    }

    public BusinessException(Throwable cause, HttpStatusCode httpStatusCode) {
        super(cause);
        this.httpStatusCode = httpStatusCode;
    }

    public BusinessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace, HttpStatusCode httpStatusCode) {
        super(message, cause, enableSuppression, writableStackTrace);
        this.httpStatusCode = httpStatusCode;
    }

    public HttpStatusCode getHttpStatusCode() {
        return httpStatusCode;
    }
}
