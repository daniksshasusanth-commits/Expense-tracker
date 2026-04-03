package javax.servlet;

import java.io.Serializable;

public abstract class GenericServlet implements Servlet, Serializable {
    private transient ServletContext servletContext;

    public void init() throws ServletException {
    }

    public ServletContext getServletContext() {
        return servletContext;
    }

    public void setServletContext(ServletContext servletContext) {
        this.servletContext = servletContext;
    }
}
