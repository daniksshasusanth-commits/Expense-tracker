import java.io.*;
import java.net.URLEncoder;
import javax.servlet.*;
import javax.servlet.http.*;

public class LoginServlet extends HttpServlet {

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String identifier=normalize(request.getParameter("identifier"));
if(identifier.isEmpty())
identifier=normalize(request.getParameter("username"));
String pass=normalize(request.getParameter("password"));
UserRecord user=UserStore.findByIdentifier(getServletContext(),identifier);

if(user!=null && user.getPassword().equals(pass))
{
response.sendRedirect("welcome.html?user="+URLEncoder.encode(user.getUsername(),"UTF-8"));
}
else
{
response.sendRedirect("index.html?loginError=1");
}

}

private String normalize(String value){
return value==null ? "" : value.trim();
}
}
