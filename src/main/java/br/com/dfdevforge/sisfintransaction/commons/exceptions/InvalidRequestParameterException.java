package br.com.dfdevforge.sisfintransaction.commons.exceptions;

public class InvalidRequestParameterException extends BaseException implements HttpStatusBadRequest {
	private static final long serialVersionUID = 1L;

	public InvalidRequestParameterException(String parameterName, String detail) {
		super("Invalid Parameter: " + parameterName, detail);
	}
}
