import java.io.*;
import java.net.URLEncoder;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class DeleteExpenseServlet extends HttpServlet {

protected void doGet(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String requestedUser=sanitize(request.getParameter("user"));
String expenseId=sanitize(request.getParameter("id"));
int deleteIndex=parseDeleteIndex(expenseId);
List<ExpenseRecord> allRecords=ExpenseStore.loadExpenses(getServletContext(),resolveDefaultUser(requestedUser));
List<ExpenseRecord> remainingRecords=new ArrayList<>();
int visibleIndex=0;
boolean deleted=false;

for(ExpenseRecord record:allRecords)
{
if(record.matchesUser(requestedUser))
{
boolean matchesRecordId=!expenseId.isEmpty() && record.matchesId(expenseId);
boolean matchesVisibleIndex=deleteIndex>=0 && visibleIndex==deleteIndex;

if(!deleted && (matchesRecordId || matchesVisibleIndex))
{
visibleIndex++;
deleted=true;
continue;
}

visibleIndex++;
}

remainingRecords.add(record);
}

ExpenseStore.saveExpenses(getServletContext(),remainingRecords);

String redirectUrl="viewExpense";
if(!requestedUser.isEmpty())
redirectUrl+="?user="+URLEncoder.encode(requestedUser,"UTF-8");

response.sendRedirect(redirectUrl+(redirectUrl.contains("?") ? "&" : "?")+(deleted ? "deleted=1" : "error=delete"));

}

private int parseDeleteIndex(String value){
try
{
return Integer.parseInt(value);
}
catch(NumberFormatException ex)
{
return -1;
}
}

private String resolveDefaultUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String sanitize(String value){
return value==null ? "" : value.trim();
}
}
