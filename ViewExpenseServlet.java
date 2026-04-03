import java.io.*;
import java.net.URLEncoder;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class ViewExpenseServlet extends HttpServlet {

private static final DateTimeFormatter WEEK_LABEL=DateTimeFormatter.ofPattern("dd MMM uuuu",Locale.US);

protected void doGet(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

response.setContentType("text/html");

String requestedUser=sanitize(request.getParameter("user"));
List<ExpenseRecord> visibleRecords=ExpenseAnalytics.filterByUser(
ExpenseStore.loadExpenses(getServletContext(),resolveDefaultUser(requestedUser)),
requestedUser
);
visibleRecords=ExpenseAnalytics.sortByDateDescending(visibleRecords);

double total=ExpenseAnalytics.totalAmount(visibleRecords);
ExpenseRecord highestRecord=ExpenseAnalytics.largestExpense(visibleRecords);
LocalDate today=LocalDate.now();
YearMonth currentMonth=YearMonth.now();
double monthTotal=ExpenseAnalytics.totalForMonth(visibleRecords,currentMonth);
double weekTotal=ExpenseAnalytics.totalForWeek(visibleRecords,today);
Map<String,List<ExpenseRecord>> groupedRecords=ExpenseAnalytics.groupByDisplayDate(visibleRecords);
Map<String,Double> groupedTotals=new LinkedHashMap<>();

for(Map.Entry<String,List<ExpenseRecord>> entry:groupedRecords.entrySet())
groupedTotals.put(entry.getKey(),ExpenseAnalytics.totalAmount(entry.getValue()));

UserSettings settings=requestedUser.isEmpty() ? null : UserSettingsStore.loadForUser(getServletContext(),requestedUser);
String displayUser=requestedUser.isEmpty() ? "All Users" : requestedUser;
String dashboardLink=requestedUser.isEmpty() ? "dashboard.html" : "dashboard.html?user="+URLEncoder.encode(requestedUser,"UTF-8");
String chartLink=buildUrl("chart.html",requestedUser,"");
String weeklyReportLink=buildUrl("expenseReport",requestedUser,"period=weekly");
String monthlyReportLink=buildUrl("expenseReport",requestedUser,"period=monthly");
String statusMessage=resolveStatusMessage(request);
String statusType=resolveStatusType(request);

PrintWriter out=response.getWriter();

out.println("<!DOCTYPE html>");
out.println("<html>");
out.println("<head>");
out.println("<title>Expense List</title>");
out.println("<link rel='stylesheet' href='style.css'>");
out.println("</head>");
out.println("<body class='page-shell chart-page'>");
out.println("<main class='chart-page-shell'>");
out.println("<section class='hero-card'>");
out.println("<div>");
out.println("<p class='eyebrow'>Expense Tracker</p>");
out.println("<h1>Expense list for "+escapeHtml(displayUser)+"</h1>");
out.println("<p class='hero-copy'>Grouped by day, with update and delete actions ready for each saved expense.</p>");
out.println("</div>");
out.println("<div class='inline-actions'>");
out.println("<a class='secondary-button' href='"+dashboardLink+"'>Back to dashboard</a>");
out.println("<a class='secondary-button' href='"+chartLink+"'>Open chart</a>");
out.println("<a class='secondary-button' href='"+weeklyReportLink+"'>Weekly report</a>");
out.println("<a class='primary-button' href='"+monthlyReportLink+"'>Monthly report</a>");
out.println("</div>");
out.println("</section>");

out.println("<section class='summary-grid'>");
out.println("<article class='summary-card'><span>Total spent</span><strong>Rs. "+ExpenseAnalytics.formatAmount(total)+"</strong></article>");
out.println("<article class='summary-card'><span>Saved expenses</span><strong>"+visibleRecords.size()+"</strong></article>");
out.println("<article class='summary-card'><span>Largest entry</span><strong>"+escapeHtml(highestRecord==null ? "No expenses yet" : highestRecord.getName())+"</strong></article>");
out.println("<article class='summary-card'><span>This month</span><strong>Rs. "+ExpenseAnalytics.formatAmount(monthTotal)+"</strong></article>");
out.println("</section>");

if(!statusMessage.isEmpty())
out.println("<div class='status-message "+statusType+"'>"+escapeHtml(statusMessage)+"</div>");

if(settings!=null && settings.isBudgetAlertsEnabled())
{
if(settings.hasBudgetLimit())
{
double budgetLimit=settings.getBudgetLimit();

if(monthTotal>budgetLimit)
{
out.println("<div class='status-message warning'>Monthly limit exceeded by Rs. "+ExpenseAnalytics.formatAmount(monthTotal-budgetLimit)+". Current month total: Rs. "+ExpenseAnalytics.formatAmount(monthTotal)+".</div>");
}
else
{
out.println("<div class='status-message info'>Monthly limit set to Rs. "+ExpenseAnalytics.formatAmount(budgetLimit)+". Remaining budget this month: Rs. "+ExpenseAnalytics.formatAmount(budgetLimit-monthTotal)+".</div>");
}
}
else
{
out.println("<div class='status-message info'>Budget notifications are enabled. Add a monthly limit from the dashboard to activate money alerts.</div>");
}
}

if(settings!=null && settings.isWeeklyReportEnabled())
{
LocalDate weekStart=ExpenseAnalytics.weekStart(today);
LocalDate weekEnd=weekStart.plusDays(6);
out.println("<div class='status-message info'>Weekly report for "+weekStart.format(WEEK_LABEL)+" to "+weekEnd.format(WEEK_LABEL)+": "+ExpenseAnalytics.countForWeek(visibleRecords,today)+" expenses, Rs. "+ExpenseAnalytics.formatAmount(weekTotal)+" spent.</div>");
}

out.println("<section class='glass-card'>");
out.println("<h2>Expenses separated by date</h2>");
out.println("<p class='section-copy light-copy'>Each day is grouped together so it is easier to review daily spending and rename or delete entries from the list.</p>");

if(visibleRecords.isEmpty())
{
out.println("<div class='empty-state'>No expenses saved yet. Add one from the dashboard to see it here.</div>");
}
else
{
out.println("<table class='data-table'>");
out.println("<thead><tr><th>#</th><th>Name</th><th>Category</th><th>Amount</th><th>Action</th></tr></thead>");
out.println("<tbody>");

int rowNumber=1;

for(Map.Entry<String,List<ExpenseRecord>> entry:groupedRecords.entrySet())
{
String groupLabel=entry.getKey();
List<ExpenseRecord> dayRecords=entry.getValue();

out.println("<tr class='date-group-row'><td colspan='5'><div class='group-label'><strong>"+escapeHtml(groupLabel)+"</strong><span>"+dayRecords.size()+" entries - Rs. "+ExpenseAnalytics.formatAmount(groupedTotals.get(groupLabel))+"</span></div></td></tr>");

for(ExpenseRecord record:dayRecords)
{
out.println("<tr>");
out.println("<td>"+rowNumber+"</td>");
out.println("<td>"+escapeHtml(record.getName())+"</td>");
out.println("<td>"+escapeHtml(record.getCategory())+"</td>");
out.println("<td>Rs. "+ExpenseAnalytics.formatAmount(record.getAmount())+"</td>");
out.println("<td>");
out.println("<div class='action-stack'>");
out.println("<form action='updateExpense' method='post' class='rename-form'>");
out.println("<input type='hidden' name='user' value='"+escapeHtml(requestedUser)+"'>");
out.println("<input type='hidden' name='id' value='"+escapeHtml(record.getId())+"'>");
out.println("<input class='compact-input' type='text' name='name' value='"+escapeHtml(record.getName())+"' required>");
out.println("<button class='table-link table-button' type='submit'>Update name</button>");
out.println("</form>");
out.println("<a class='table-link delete-link' href='"+buildUrl("deleteExpense",requestedUser,"id="+URLEncoder.encode(record.getId(),"UTF-8"))+"'>Delete</a>");
out.println("</div>");
out.println("</td>");
out.println("</tr>");
rowNumber++;
}
}

out.println("</tbody>");
out.println("</table>");
}

out.println("</section>");
out.println("</main>");
out.println("</body>");
out.println("</html>");

}

private String buildUrl(String path,String requestedUser,String extraQuery) throws UnsupportedEncodingException{
StringBuilder url=new StringBuilder(path);
boolean hasQuery=false;

if(!requestedUser.isEmpty())
{
url.append("?user=").append(URLEncoder.encode(requestedUser,"UTF-8"));
hasQuery=true;
}

if(extraQuery!=null && !extraQuery.isEmpty())
url.append(hasQuery ? "&" : "?").append(extraQuery);

return url.toString();
}

private String resolveDefaultUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String resolveStatusMessage(HttpServletRequest request){
String error=sanitize(request.getParameter("error"));

if("rename".equalsIgnoreCase(error))
return "Please enter a valid name to update this expense.";

if("delete".equalsIgnoreCase(error))
return "That expense could not be deleted. Please try again.";

if("name".equalsIgnoreCase(sanitize(request.getParameter("updated"))))
return "Expense name updated successfully.";

if("1".equals(sanitize(request.getParameter("deleted"))))
return "Expense deleted from the list.";

return "";
}

private String resolveStatusType(HttpServletRequest request){
String error=sanitize(request.getParameter("error"));
return error.isEmpty() ? "success" : "error";
}

private String sanitize(String value){
return value==null ? "" : value.trim();
}

private String escapeHtml(String value){
String text=value==null ? "" : value;
return text
.replace("&","&amp;")
.replace("<","&lt;")
.replace(">","&gt;")
.replace("\"","&quot;")
.replace("'","&#39;");
}
}
