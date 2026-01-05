package com.codzs.config;

import com.codzs.context.FilterContext;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.core.annotation.Order;

import java.io.IOException;
import java.util.*;

@WebFilter(urlPatterns = "/*")
@Order(1) // Execute early in filter chain
public class LabelProcessingFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestUri = httpRequest.getRequestURI();
        
        // Add debug logging to see if filter is invoked
        System.out.println("LabelProcessingFilter invoked for URI: " + requestUri);

        // Check if this is a config server request pattern: /{application}/{profile}/{label}
        if (isConfigServerRequest(requestUri)) {
            System.out.println("Processing config server request: " + requestUri);
            // Create wrapper to modify the request
            HttpServletRequestWrapper wrapper = new LabelModifyingRequestWrapper(httpRequest);
            chain.doFilter(wrapper, response);
        } else {
            System.out.println("Not a config server request, passing through: " + requestUri);
            chain.doFilter(request, response);
        }
    }

    private boolean isConfigServerRequest(String uri) {
        // Match pattern: /{application}/{profile}/{label} or /{application}/{profile}
        String[] parts = uri.split("/");
        return parts.length >= 3 && !uri.startsWith("/actuator") && !uri.startsWith("/custom");
    }

    private static class LabelModifyingRequestWrapper extends HttpServletRequestWrapper {
        private final String modifiedRequestUri;
        private final Map<String, String[]> modifiedParameters;

        public LabelModifyingRequestWrapper(HttpServletRequest request) {
            super(request);
            
            String originalUri = request.getRequestURI();
            String[] pathParts = originalUri.split("/");
            
            // Process if we have a label part (4th segment)
            if (pathParts.length >= 4) {
                String labelPart = pathParts[3];
                String processedLabel = processLabels(labelPart);
                
                // Reconstruct URI with processed label
                pathParts[3] = processedLabel;
                this.modifiedRequestUri = String.join("/", pathParts);
            } else {
                this.modifiedRequestUri = originalUri;
            }
            
            // Copy original parameters
            this.modifiedParameters = new HashMap<>(request.getParameterMap());
        }

        private String processLabels(String labelPart) {
            if (labelPart == null || labelPart.trim().isEmpty()) {
                return labelPart;
            }

            // Split labels by comma
            String[] labels = labelPart.split(",");
            List<String> remainingLabels = new ArrayList<>();
            List<String> mfLabels = new ArrayList<>();

            for (String label : labels) {
                String trimmedLabel = label.trim();
                if (trimmedLabel.startsWith("MF_")) {
                    // Extract MF_ labels for ThreadLocal
                    mfLabels.add(trimmedLabel.replace("MF_", ""));
                } else {
                    // Keep regular labels for controller
                    remainingLabels.add(trimmedLabel);
                }
            }

            // Set MF_ labels in ThreadLocal
            if (!mfLabels.isEmpty()) {
                FilterContext.setFilter(String.join(",", mfLabels));
            }

            // Return remaining labels (or empty string if none)
            return remainingLabels.isEmpty() ? "" : String.join(",", remainingLabels);
        }

        @Override
        public String getRequestURI() {
            return modifiedRequestUri;
        }

        @Override
        public StringBuffer getRequestURL() {
            StringBuffer originalUrl = super.getRequestURL();
            String originalUri = super.getRequestURI();
            
            // Replace the URI part in the URL
            if (!originalUri.equals(modifiedRequestUri)) {
                int uriIndex = originalUrl.indexOf(originalUri);
                if (uriIndex >= 0) {
                    originalUrl.replace(uriIndex, uriIndex + originalUri.length(), modifiedRequestUri);
                }
            }
            return originalUrl;
        }

        @Override
        public String getServletPath() {
            return modifiedRequestUri;
        }

        @Override
        public String getParameter(String name) {
            if (modifiedParameters.containsKey(name)) {
                String[] values = modifiedParameters.get(name);
                return values.length > 0 ? values[0] : null;
            }
            return super.getParameter(name);
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return Collections.unmodifiableMap(modifiedParameters);
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return Collections.enumeration(modifiedParameters.keySet());
        }

        @Override
        public String[] getParameterValues(String name) {
            return modifiedParameters.get(name);
        }
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }
}