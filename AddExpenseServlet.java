import java.io.*;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.servlet.*;
import javax.servlet.http.*;

public class AddExpenseServlet extends HttpServlet {

protected void doPost(HttpServletRequest request,HttpServletResponse response)
throws ServletException,IOException{

String username=sanitize(request.getParameter("username"));
String name=sanitize(request.getParameter("name"));
String category=sanitize(request.getParameter("category"));
String otherCategory=sanitize(request.getParameter("otherCategory"));
String amountText=sanitize(request.getParameter("amount"));
String expenseDateText=sanitize(request.getParameter("expenseDate"));

if(username.isEmpty())
username="admin";

if("Other".equalsIgnoreCase(category))
{
if(otherCategory.isEmpty())
{
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(username,"UTF-8")+"&error=category");
return;
}

category=otherCategory;
}

double amount;
LocalDate expenseDate;

try
{
amount=Double.parseDouble(amountText);
expenseDate=parseExpenseDate(expenseDateText);
}
catch(NumberFormatException ex)
{
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(username,"UTF-8")+"&error=amount");
return;
}
catch(DateTimeParseException ex)
{
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(username,"UTF-8")+"&error=date");
return;
}

if(amount<=0 || name.isEmpty() || category.isEmpty())
{
response.sendRedirect("dashboard.html?user="+URLEncoder.encode(username,"UTF-8")+"&error=amount");
return;
}

try(FileWriter fw=new FileWriter(ExpenseStore.getExpensesFile(getServletContext()),true))
{
fw.write(new ExpenseRecord(username,name,category,amount,expenseDate).toLine()+"\n");
}

response.sendRedirect("dashboard.html?user="+URLEncoder.encode(username,"UTF-8"));

}

private String sanitize(String value){
return value==null ? "" : value.trim().replace(',',' ');
}

private LocalDate parseExpenseDate(String value){
String text=sanitize(value);
return text.isEmpty() ? LocalDate.now() : LocalDate.parse(text);
}
}
