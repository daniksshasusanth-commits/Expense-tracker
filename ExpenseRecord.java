import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.UUID;

public class ExpenseRecord {

private final String id;
private final String user;
private final String name;
private final String category;
private final double amount;
private final LocalDate expenseDate;

public ExpenseRecord(String user,String name,String category,double amount){
this("",user,name,category,amount,null);
}

public ExpenseRecord(String user,String name,String category,double amount,LocalDate expenseDate){
this("",user,name,category,amount,expenseDate);
}

public ExpenseRecord(String id,String user,String name,String category,double amount,LocalDate expenseDate){
this.id=normalizeId(id);
this.user=clean(user);
this.name=clean(name);
this.category=clean(category);
this.amount=amount;
this.expenseDate=expenseDate;
}

public static ExpenseRecord fromLine(String line,String defaultUser,int lineNumber){
if(line==null || line.trim().isEmpty())
return null;

String[] parts=line.split(",",-1);

try
{
if(parts.length>=7 && "v2".equalsIgnoreCase(parts[0].trim()))
return new ExpenseRecord(parts[2],parts[1],parts[3],parts[4],Double.parseDouble(parts[5].trim()),parseDate(parts[6]));

if(parts.length>=4)
return new ExpenseRecord(legacyId(lineNumber),parts[0],parts[1],parts[2],Double.parseDouble(parts[3].trim()),null);

if(parts.length>=3)
return new ExpenseRecord(legacyId(lineNumber),defaultUser,parts[0],parts[1],Double.parseDouble(parts[2].trim()),null);
}
catch(NumberFormatException ex)
{
return null;
}

return null;
}

public String getId(){
return id;
}

public String getUser(){
return user;
}

public String getName(){
return name;
}

public String getCategory(){
return category;
}

public double getAmount(){
return amount;
}

public LocalDate getExpenseDate(){
return expenseDate;
}

public boolean hasExpenseDate(){
return expenseDate!=null;
}

public boolean matchesUser(String requestedUser){
String filter=clean(requestedUser);
return filter.isEmpty() || user.equalsIgnoreCase(filter);
}

public boolean matchesId(String requestedId){
return id.equals(clean(requestedId));
}

public ExpenseRecord withName(String updatedName){
return new ExpenseRecord(id,user,updatedName,category,amount,expenseDate);
}

public String toLine(){
String dateText=expenseDate==null ? "" : expenseDate.toString();
return "v2,"+user+","+id+","+name+","+category+","+amount+","+dateText;
}

private static LocalDate parseDate(String value){
String text=clean(value);
if(text.isEmpty())
return null;

try
{
return LocalDate.parse(text);
}
catch(DateTimeParseException ex)
{
return null;
}
}

private static String normalizeId(String value){
String cleaned=clean(value).replace(' ','-');
return cleaned.isEmpty() ? "expense-"+UUID.randomUUID().toString() : cleaned;
}

private static String legacyId(int lineNumber){
return "legacy-"+Math.max(1,lineNumber);
}

private static String clean(String value){
return value==null ? "" : value.trim().replace(',',' ');
}
}
