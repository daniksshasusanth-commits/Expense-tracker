package javax.servlet.http;

import java.io.IOException;
import java.io.PrintWriter;

public interface HttpServletResponse {
    void sendRedirect(String location) throws IOException;

    PrintWriter getWriter() throws IOException;

    void setContentType(String type);
}
