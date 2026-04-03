import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class SignupServlet extends HttpServlet {

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String username=normalize(request.getParameter("username"));
String email=normalize(request.getParameter("email"));
String phone=normalize(request.getParameter("phone"));
String password=normalize(request.getParameter("password"));

if(username.isEmpty() || password.isEmpty())
{
response.sendRedirect("index.html?signupError=basic");
return;
}

if(email.isEmpty() && phone.isEmpty())
{
response.sendRedirect("index.html?signupError=contact");
return;
}

if(!email.isEmpty() && !isValidEmail(email))
{
response.sendRedirect("index.html?signupError=email");
return;
}

if(!phone.isEmpty() && UserRecord.normalizePhone(phone).length()<10)
{
response.sendRedirect("index.html?signupError=phone");
return;
}

List<UserRecord> users=UserStore.loadUsers(getServletContext());

for(UserRecord user:users)
{
if(user.hasUsername(username))
{
response.sendRedirect("index.html?signupError=username");
return;
}

if(!email.isEmpty() && user.hasEmail(email))
{
response.sendRedirect("index.html?signupError=emailExists");
return;
}

if(!phone.isEmpty() && user.hasPhone(phone))
{
response.sendRedirect("index.html?signupError=phoneExists");
return;
}
}

users.add(new UserRecord(username,email,phone,password));
UserStore.saveUsers(getServletContext(),users);

response.sendRedirect("welcome.html?user="+URLEncoder.encode(username,"UTF-8")+"&created=1");
}

private String normalize(String value){
return value==null ? "" : value.trim();
}

private boolean isValidEmail(String email){
return email.contains("@") && email.indexOf('@')>0 && email.indexOf('@')<email.length()-1;
}
}
