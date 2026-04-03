import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class ClearUserDataServlet extends HttpServlet {

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String requestedUser=resolveUser(request.getParameter("user"));
String scope=sanitize(request.getParameter("scope"));
List<ExpenseRecord> allRecords=ExpenseStore.loadExpenses(getServletContext(),requestedUser);
List<ExpenseRecord> remainingRecords=new ArrayList<>();
boolean removedAnyExpenses=false;

for(ExpenseRecord record:allRecords)
{
if(record.matchesUser(requestedUser))
{
removedAnyExpenses=true;
continue;
}

remainingRecords.add(record);
}

ExpenseStore.saveExpenses(getServletContext(),remainingRecords);

if("all".equalsIgnoreCase(scope))
UserSettingsStore.removeForUser(getServletContext(),requestedUser);

StringBuilder redirectUrl=new StringBuilder("dashboard.html?user=");
redirectUrl.append(URLEncoder.encode(requestedUser,"UTF-8"));

if("all".equalsIgnoreCase(scope))
redirectUrl.append("&cleared=all");
else
redirectUrl.append("&cleared=expenses");

if(!removedAnyExpenses)
redirectUrl.append("&empty=1");

response.sendRedirect(redirectUrl.toString());
}

private String resolveUser(String value){
String user=sanitize(value);
return user.isEmpty() ? "admin" : user;
}

private String sanitize(String value){
return value==null ? "" : value.trim().replace(',',' ');
}
}
