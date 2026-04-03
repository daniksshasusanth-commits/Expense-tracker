import java.io.*;
import java.net.URLEncoder;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import javax.servlet.*;
import javax.servlet.http.*;

public class ExpenseReportServlet extends HttpServlet {

private static final String[] DEFAULT_CATEGORIES={"Food","Travel","Shopping","Bills","Other"};
private static final DateTimeFormatter WEEK_LABEL=DateTimeFormatter.ofPattern("dd MMM uuuu",Locale.US);

protected void doGet(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

response.setContentType("text/html");

String requestedUser=sanitize(request.getParameter("user"));
String period=sanitize(request.getParameter("period"));
LocalDate referenceDate=parseDate(request.getParameter("referenceDate"),LocalDate.now());
YearMonth selectedMonth=parseMonth(request.getParameter("month"),YearMonth.now());
boolean weeklyReport="weekly".equalsIgnoreCase(period);
List<ExpenseRecord> visibleRecords=ExpenseAnalytics.filterByUser(ExpenseStore.loadExpenses(getServletContext(),resolveDefaultUser(requestedUser)),requestedUser);
List<ExpenseRecord> reportRecords=new ArrayList<>();
int undatedCount=0;

for(ExpenseRecord record:visibleRecords)
{
if(!record.hasExpenseDate())
{
undatedCount++;
continue;
}

if(weeklyReport)
{
if(ExpenseAnalytics.isInWeek(record,referenceDate))
reportRecords.add(record);
}
else
{
if(YearMonth.from(record.getExpenseDate()).equals(selectedMonth))
reportRecords.add(record);
}
}

reportRecords=ExpenseAnalytics.sortByDateDescending(reportRecords);

double total=ExpenseAnalytics.totalAmount(reportRecords);
ExpenseRecord largestRecord=ExpenseAnalytics.largestExpense(reportRecords);
Map<String,Double> categoryTotals=ExpenseAnalytics.totalsByCategory(reportRecords,DEFAULT_CATEGORIES);
Map<String,Double> dailyTotals=new LinkedHashMap<>();
Map<String,Integer> dailyCounts=new LinkedHashMap<>();

for(ExpenseRecord record:reportRecords)
{
String dateKey=ExpenseAnalytics.displayDate(record.getExpenseDate());

if(!dailyTotals.containsKey(dateKey))
{
dailyTotals.put(dateKey,0.0);
dailyCounts.put(dateKey,0);
}

dailyTotals.put(dateKey,dailyTotals.get(dateKey)+record.getAmount());
dailyCounts.put(dateKey,dailyCounts.get(dateKey)+1);
}

String encodedUser=requestedUser.isEmpty() ? "" : URLEncoder.encode(requestedUser,"UTF-8");
String dashboardLink=requestedUser.isEmpty() ? "dashboard.html" : "dashboard.html?user="+encodedUser;
String listLink=requestedUser.isEmpty() ? "viewExpense" : "viewExpense?user="+encodedUser;
String chartLink=requestedUser.isEmpty() ? "chart.html" : "chart.html?user="+encodedUser;
String displayUser=requestedUser.isEmpty() ? "All Users" : requestedUser;
String periodTitle=weeklyReport ? "Weekly expenditure report" : "Monthly expenditure report";
String periodSubtitle=weeklyReport ? buildWeeklyLabel(referenceDate) : ExpenseAnalytics.displayMonth(selectedMonth);

PrintWriter out=response.getWriter();

out.println("<!DOCTYPE html>");
out.println("<html>");
out.println("<head>");
out.println("<title>"+escapeHtml(periodTitle)+"</title>");
out.println("<link rel='stylesheet' href='style.css'>");
out.println("</head>");
out.println("<body class='page-shell chart-page'>");
out.println("<main class='chart-page-shell'>");
out.println("<section class='hero-card'>");
out.println("<div>");
out.println("<p class='eyebrow'>Expense Tracker</p>");
out.println("<h1>"+escapeHtml(periodTitle)+"</h1>");
out.println("<p class='hero-copy'>"+escapeHtml(displayUser)+" - "+escapeHtml(periodSubtitle)+"</p>");
out.println("</div>");
out.println("<div class='inline-actions'>");
out.println("<a class='secondary-button' href='"+dashboardLink+"'>Dashboard</a>");
out.println("<a class='secondary-button' href='"+listLink+"'>Expense list</a>");
out.println("<a class='primary-button' href='"+chartLink+"'>Open chart</a>");
out.println("</div>");
out.println("</section>");

out.println("<section class='glass-card'>");
out.println("<h2>Generate a report</h2>");
out.println("<form action='expenseReport' method='get' class='report-filter-form'>");

if(!requestedUser.isEmpty())
out.println("<input type='hidden' name='user' value='"+escapeHtml(requestedUser)+"'>");

out.println("<label class='field-label'>");
out.println("<span>Report type</span>");
out.println("<select name='period'>");
out.println("<option value='weekly'"+(weeklyReport ? " selected" : "")+">Weekly</option>");
out.println("<option value='monthly'"+(weeklyReport ? "" : " selected")+">Monthly</option>");
out.println("</select>");
out.println("</label>");

out.println("<label class='field-label'>");
out.println("<span>Week reference date</span>");
out.println("<input type='date' name='referenceDate' value='"+referenceDate.toString()+"'>");
out.println("</label>");

out.println("<label class='field-label'>");
out.println("<span>Month</span>");
out.println("<input type='month' name='month' value='"+selectedMonth.toString()+"'>");
out.println("</label>");

out.println("<button type='submit'>Generate report</button>");
out.println("</form>");
out.println("</section>");

out.println("<section class='summary-grid'>");
out.println("<article class='summary-card'><span>Period total</span><strong>Rs. "+ExpenseAnalytics.formatAmount(total)+"</strong></article>");
out.println("<article class='summary-card'><span>Included expenses</span><strong>"+reportRecords.size()+"</strong></article>");
out.println("<article class='summary-card'><span>Average expense</span><strong>Rs. "+ExpenseAnalytics.formatAmount(ExpenseAnalytics.averageAmount(reportRecords))+"</strong></article>");
out.println("<article class='summary-card'><span>Largest expense</span><strong>"+escapeHtml(largestRecord==null ? "No expenses yet" : largestRecord.getName())+"</strong></article>");
out.println("</section>");

if(undatedCount>0)
out.println("<div class='status-message info'>"+undatedCount+" expense entries do not have a saved date, so they are not included in period-based reports yet.</div>");

out.println("<section class='chart-grid'>");
out.println("<article class='glass-card'>");
out.println("<h2>Daily totals</h2>");

if(dailyTotals.isEmpty())
{
out.println("<div class='empty-state'>No expenses matched this report period yet.</div>");
}
else
{
out.println("<table class='data-table'>");
out.println("<thead><tr><th>Date</th><th>Entries</th><th>Total</th></tr></thead>");
out.println("<tbody>");

for(Map.Entry<String,Double> entry:dailyTotals.entrySet())
out.println("<tr><td>"+escapeHtml(entry.getKey())+"</td><td>"+dailyCounts.get(entry.getKey())+"</td><td>Rs. "+ExpenseAnalytics.formatAmount(entry.getValue())+"</td></tr>");

out.println("</tbody>");
out.println("</table>");
}

out.println("</article>");
out.println("<article class='glass-card'>");
out.println("<h2>Category totals</h2>");

if(reportRecords.isEmpty())
{
out.println("<div class='empty-state'>Add expenses with dates to start building weekly and monthly category reports.</div>");
}
else
{
out.println("<table class='data-table'>");
out.println("<thead><tr><th>Category</th><th>Total</th></tr></thead>");
out.println("<tbody>");

for(Map.Entry<String,Double> entry:categoryTotals.entrySet())
{
if(entry.getValue()<=0)
continue;

out.println("<tr><td>"+escapeHtml(entry.getKey())+"</td><td>Rs. "+ExpenseAnalytics.formatAmount(entry.getValue())+"</td></tr>");
}

out.println("</tbody>");
out.println("</table>");
}

out.println("</article>");
out.println("</section>");

out.println("<section class='glass-card'>");
out.println("<h2>Included expenses</h2>");

if(reportRecords.isEmpty())
{
out.println("<div class='empty-state'>No expenses are available for this selected report period.</div>");
}
else
{
out.println("<table class='data-table'>");
out.println("<thead><tr><th>#</th><th>Date</th><th>Name</th><th>Category</th><th>Amount</th></tr></thead>");
out.println("<tbody>");

for(int i=0;i<reportRecords.size();i++)
{
ExpenseRecord record=reportRecords.get(i);
out.println("<tr>");
out.println("<td>"+(i+1)+"</td>");
out.println("<td>"+escapeHtml(ExpenseAnalytics.displayDate(record.getExpenseDate()))+"</td>");
out.println("<td>"+escapeHtml(record.getName())+"</td>");
out.println("<td>"+escapeHtml(record.getCategory())+"</td>");
out.println("<td>Rs. "+ExpenseAnalytics.formatAmount(record.getAmount())+"</td>");
out.println("</tr>");
}

out.println("</tbody>");
out.println("</table>");
}

out.println("</section>");
out.println("</main>");
out.println("</body>");
out.println("</html>");
}

private String buildWeeklyLabel(LocalDate referenceDate){
LocalDate weekStart=ExpenseAnalytics.weekStart(referenceDate);
LocalDate weekEnd=weekStart.plusDays(6);
return weekStart.format(WEEK_LABEL)+" to "+weekEnd.format(WEEK_LABEL);
}

private LocalDate parseDate(String value,LocalDate fallback){
String text=sanitize(value);
if(text.isEmpty())
return fallback;

try
{
return LocalDate.parse(text);
}
catch(DateTimeParseException ex)
{
return fallback;
}
}

private YearMonth parseMonth(String value,YearMonth fallback){
String text=sanitize(value);
if(text.isEmpty())
return fallback;

try
{
return YearMonth.parse(text);
}
catch(DateTimeParseException ex)
{
return fallback;
}
}

private String resolveDefaultUser(String requestedUser){
return requestedUser.isEmpty() ? "admin" : requestedUser;
}

private String sanitize(String value){
return value==null ? "" : value.trim().replace(',',' ');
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
