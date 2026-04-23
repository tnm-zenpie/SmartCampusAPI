package providers;

import java.io.IOException;
import java.util.logging.Logger;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ApiLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {
    
    // Create the logger
    private static final Logger logger = Logger.getLogger(ApiLoggingFilter.class.getName());

    // Intercepts INCOMING requests
    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        logger.info("Incoming Request: " + requestContext.getMethod() + " - " + requestContext.getUriInfo().getRequestUri());
    }

    // Intercepts OUTGOING responses
    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        logger.info("Outgoing Response Status: " + responseContext.getStatus());
    }
}