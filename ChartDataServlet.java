import java.io.*;
import java.time.YearMonth;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class ChartDataServlet extends HttpServlet {

private static final String[] DEFAULT_CATEGORIES={"Food","Travel","Shopping","Bills","Other"};

protected void doGet(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

response.setContentType("application/json");

String requestedUser=sanitize(request.getParameter("user"));
List<ExpenseRecord> allRecords=ExpenseStore.loadExpenses(getServletContext(),resolveDefaultUser(requestedUser));
List<ExpenseRecord> visibleRecords=ExpenseAnalytics.filterByUser(allRecords,requestedUser);

visibleRecords.sort(Comparator.comparingDouble(ExpenseRecord::getAmount).reversed());
Map<String,Double> categoryTotals=ExpenseAnalytics.totalsByCategory(visibleRecords,DEFAULT_CATEGORIES);
double total=ExpenseAnalytics.totalAmount(visibleRecords);
double monthTotal=ExpenseAnalytics.totalForMonth(visibleRecords,YearMonth.now());

PrintWriter out=response.getWriter();
out.print("{");
out.print("\"user\":\""+escapeJson(requestedUser)+"\",");
out.print("\"count\":"+visibleRecords.size()+",");
out.print("\"total\":"+formatNumber(total)+",");
out.print("\"currentMonthTotal\":"+formatNumber(monthTotal)+",");
out.print("\"categories\":[");

boolean first=true;

for(Map.Entry<String,Double> entry:categoryTotals.entrySet())
{
if(!first)
out.print(",");

out.print("{\"label\":\""+escapeJson(entry.getKey())+"\",\"amount\":"+formatNumber(entry.getValue())+"}");
first=false;
}

out.print("],");
out.print("\"entries\":[");

for(int i=0;i<visibleRecords.size();i++)
{
ExpenseRecord record=visibleRecords.get(i);

if(i>0)
out.print(",");

out.print("{");
out.print("\"name\":\""+escapeJson(record.getName())+"\",");
out.print("\"category\":\""+escapeJson(record.getCategory())+"\",");
out.print("\"amount\":"+formatNumber(record.getAmount())+",");
out.print("\"date\":\""+escapeJson(record.hasExpenseDate() ? record.getExpenseDate().toString() : "")+"\",");
out.print("\"displayDate\":\""+escapeJson(ExpenseAnalytics.displayDate(record.getExpenseDate()))+"\"");
out.print("}");
}

out.print("]");
out.print("}");
}

private String sanitize(String value){
return value==null ? "" : value.trim();
}

private String resolveDefaultUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String formatNumber(double amount){
return String.format(Locale.US,"%.2f",amount);
}

private String escapeJson(String value){
String text=value==null ? "" : value;
return text
.replace("\\","\\\\")
.replace("\"","\\\"");
}
}
