import java.io.*;
import java.net.URLEncoder;
import java.time.*;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class UserSettingsServlet extends HttpServlet {

protected void doGet(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

response.setContentType("application/json");

String requestedUser=sanitize(request.getParameter("user"));
String settingsUser=resolveSettingsUser(requestedUser);
List<ExpenseRecord> visibleRecords=ExpenseAnalytics.filterByUser(ExpenseStore.loadExpenses(getServletContext(),settingsUser),requestedUser);
UserSettings settings=UserSettingsStore.loadForUser(getServletContext(),settingsUser);
LocalDate today=LocalDate.now();
YearMonth currentMonth=YearMonth.now();
double currentWeekTotal=ExpenseAnalytics.totalForWeek(visibleRecords,today);
double currentMonthTotal=ExpenseAnalytics.totalForMonth(visibleRecords,currentMonth);
double budgetLimit=settings.getBudgetLimit();
double remainingBudget=budgetLimit-currentMonthTotal;
boolean hasLimit=settings.hasBudgetLimit();

PrintWriter out=response.getWriter();
out.print("{");
out.print("\"user\":\""+escapeJson(settingsUser)+"\",");
out.print("\"budgetLimit\":"+formatNumber(budgetLimit)+",");
out.print("\"hasLimit\":"+hasLimit+",");
out.print("\"budgetAlertsEnabled\":"+settings.isBudgetAlertsEnabled()+",");
out.print("\"weeklyReportEnabled\":"+settings.isWeeklyReportEnabled()+",");
out.print("\"currentWeekTotal\":"+formatNumber(currentWeekTotal)+",");
out.print("\"currentWeekCount\":"+ExpenseAnalytics.countForWeek(visibleRecords,today)+",");
out.print("\"currentMonthTotal\":"+formatNumber(currentMonthTotal)+",");
out.print("\"currentMonthCount\":"+ExpenseAnalytics.countForMonth(visibleRecords,currentMonth)+",");
out.print("\"remainingBudget\":"+formatNumber(remainingBudget)+",");
out.print("\"overBudget\":"+(hasLimit && currentMonthTotal>budgetLimit)+",");
out.print("\"nearBudget\":"+(hasLimit && currentMonthTotal>=budgetLimit*0.8 && currentMonthTotal<=budgetLimit)+",");
out.print("\"monthLabel\":\""+escapeJson(ExpenseAnalytics.displayMonth(currentMonth))+"\"");
out.print("}");
}

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String requestedUser=sanitize(request.getParameter("user"));
String settingsUser=resolveSettingsUser(requestedUser);
double budgetLimit;

try
{
budgetLimit=parseBudgetLimit(request.getParameter("budgetLimit"));
}
catch(NumberFormatException ex)
{
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(settingsUser,"UTF-8")+"&error=settings");
return;
}

boolean budgetAlertsEnabled=request.getParameter("budgetAlertsEnabled")!=null;
boolean weeklyReportEnabled=request.getParameter("weeklyReportEnabled")!=null;

UserSettingsStore.saveForUser(getServletContext(),new UserSettings(settingsUser,budgetLimit,budgetAlertsEnabled,weeklyReportEnabled));
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(settingsUser,"UTF-8")+"&saved=settings");
}

private double parseBudgetLimit(String value){
String text=sanitize(value);

if(text.isEmpty())
return 0;

double budgetLimit=Double.parseDouble(text);
if(budgetLimit<0)
throw new NumberFormatException("Budget limit must not be negative.");

return budgetLimit;
}

private String resolveSettingsUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String sanitize(String value){
return value==null ? "" : value.trim().replace(',',' ');
}

private String escapeJson(String value){
String text=value==null ? "" : value;
return text
.replace("\\","\\\\")
.replace("\"","\\\"");
}

private String formatNumber(double amount){
return String.format(Locale.US,"%.2f",amount);
}
}
