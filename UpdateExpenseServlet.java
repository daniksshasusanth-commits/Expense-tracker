import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class UpdateExpenseServlet extends HttpServlet {

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String requestedUser=sanitize(request.getParameter("user"));
String expenseId=sanitize(request.getParameter("id"));
String updatedName=sanitize(request.getParameter("name"));
String redirectUrl=buildRedirectUrl(requestedUser);

if(expenseId.isEmpty() || updatedName.isEmpty())
{
response.sendRedirect(appendStatus(redirectUrl,"error=rename"));
return;
}

List<ExpenseRecord> allRecords=ExpenseStore.loadExpenses(getServletContext(),resolveDefaultUser(requestedUser));
List<ExpenseRecord> updatedRecords=new ArrayList<>();
boolean updated=false;

for(ExpenseRecord record:allRecords)
{
if(!updated && record.matchesUser(requestedUser) && record.matchesId(expenseId))
{
updatedRecords.add(record.withName(updatedName));
updated=true;
}
else
{
updatedRecords.add(record);
}
}

if(updated)
{
ExpenseStore.saveExpenses(getServletContext(),updatedRecords);
response.sendRedirect(appendStatus(redirectUrl,"updated=name"));
return;
}

response.sendRedirect(appendStatus(redirectUrl,"error=rename"));
}

private String buildRedirectUrl(String requestedUser) throws UnsupportedEncodingException{
if(requestedUser.isEmpty())
return "viewExpense";

return "viewExpense?user="+URLEncoder.encode(requestedUser,"UTF-8");
}

private String appendStatus(String baseUrl,String status){
return baseUrl+(baseUrl.contains("?") ? "&" : "?")+status;
}

private String resolveDefaultUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String sanitize(String value){
return value==null ? "" : value.trim().replace(',',' ');
}
}
