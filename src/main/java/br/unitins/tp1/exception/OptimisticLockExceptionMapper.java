package br.unitins.tp1.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class OptimisticLockExceptionMapper implements ExceptionMapper<OptimisticLockException> {

    private static final String TYPE = "/problems/concurrency-conflict";

    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(OptimisticLockException exception) {
        return ProblemDetailFactory.build(
                Response.Status.CONFLICT,
                TYPE,
                "Conflito de concorrencia",
                "O registro foi alterado por outra requisicao.",
                uriInfo);
    }
}
