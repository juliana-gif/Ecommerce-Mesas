package br.unitins.tp1.exception;
 
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
 
@Provider
public class BusinessValidationExceptionMapper implements ExceptionMapper<BusinessValidationException> {
 
    private static final String TYPE_VALIDATION = "/problems/validation-error";
    private static final String TYPE_CONFLICT = "/problems/conflict";
 
    @Context
    UriInfo uriInfo;
 
    @Override
    public Response toResponse(BusinessValidationException exception) {
        boolean conflito = exception.getStatus() == Response.Status.CONFLICT;
 
        String type = conflito ? TYPE_CONFLICT : TYPE_VALIDATION;
        String title = conflito ? "Conflito" : "Erro de validacao";
 
        return ProblemDetailFactory.build(
                exception.getStatus(),
                type,
                title,
                exception.getMessage(),
                uriInfo,
                exception.getViolations());
    }
}