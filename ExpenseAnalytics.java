import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public final class ExpenseAnalytics {

private static final DateTimeFormatter DISPLAY_DATE=DateTimeFormatter.ofPattern("dd MMM uuuu",Locale.US);
private static final DateTimeFormatter DISPLAY_MONTH=DateTimeFormatter.ofPattern("MMMM uuuu",Locale.US);

private ExpenseAnalytics(){
}

public static List<ExpenseRecord> filterByUser(List<ExpenseRecord> records,String requestedUser){
List<ExpenseRecord> visibleRecords=new ArrayList<>();

for(ExpenseRecord record:records)
{
if(record.matchesUser(requestedUser))
visibleRecords.add(record);
}

return visibleRecords;
}

public static List<ExpenseRecord> sortByDateDescending(List<ExpenseRecord> records){
List<ExpenseRecord> sortedRecords=new ArrayList<>(records);
Collections.sort(sortedRecords,new Comparator<ExpenseRecord>() {
public int compare(ExpenseRecord first,ExpenseRecord second){
if(first.hasExpenseDate() && second.hasExpenseDate())
{
int dateCompare=second.getExpenseDate().compareTo(first.getExpenseDate());
if(dateCompare!=0)
return dateCompare;
}
else if(first.hasExpenseDate()!=second.hasExpenseDate())
{
return first.hasExpenseDate() ? -1 : 1;
}

int nameCompare=first.getName().compareToIgnoreCase(second.getName());
if(nameCompare!=0)
return nameCompare;

return first.getId().compareToIgnoreCase(second.getId());
}
});
return sortedRecords;
}

public static double totalAmount(List<ExpenseRecord> records){
double total=0;

for(ExpenseRecord record:records)
total+=record.getAmount();

return total;
}

public static ExpenseRecord largestExpense(List<ExpenseRecord> records){
ExpenseRecord largestRecord=null;

for(ExpenseRecord record:records)
{
if(largestRecord==null || record.getAmount()>largestRecord.getAmount())
largestRecord=record;
}

return largestRecord;
}

public static double averageAmount(List<ExpenseRecord> records){
if(records.isEmpty())
return 0;

return totalAmount(records)/records.size();
}

public static double totalForMonth(List<ExpenseRecord> records,YearMonth month){
double total=0;

for(ExpenseRecord record:records)
{
if(record.hasExpenseDate() && YearMonth.from(record.getExpenseDate()).equals(month))
total+=record.getAmount();
}

return total;
}

public static int countForMonth(List<ExpenseRecord> records,YearMonth month){
int count=0;

for(ExpenseRecord record:records)
{
if(record.hasExpenseDate() && YearMonth.from(record.getExpenseDate()).equals(month))
count++;
}

return count;
}

public static double totalForWeek(List<ExpenseRecord> records,LocalDate referenceDate){
double total=0;

for(ExpenseRecord record:records)
{
if(isInWeek(record,referenceDate))
total+=record.getAmount();
}

return total;
}

public static int countForWeek(List<ExpenseRecord> records,LocalDate referenceDate){
int count=0;

for(ExpenseRecord record:records)
{
if(isInWeek(record,referenceDate))
count++;
}

return count;
}

public static boolean isInWeek(ExpenseRecord record,LocalDate referenceDate){
if(!record.hasExpenseDate())
return false;

LocalDate weekStart=weekStart(referenceDate);
LocalDate weekEnd=weekStart.plusDays(6);
LocalDate expenseDate=record.getExpenseDate();
return !expenseDate.isBefore(weekStart) && !expenseDate.isAfter(weekEnd);
}

public static Map<String,Double> totalsByCategory(List<ExpenseRecord> records,String[] defaultCategories){
Map<String,Double> categoryTotals=new LinkedHashMap<>();

if(defaultCategories!=null)
{
for(String category:defaultCategories)
categoryTotals.put(category,0.0);
}

for(ExpenseRecord record:records)
{
if(!categoryTotals.containsKey(record.getCategory()))
categoryTotals.put(record.getCategory(),0.0);

categoryTotals.put(record.getCategory(),categoryTotals.get(record.getCategory())+record.getAmount());
}

return categoryTotals;
}

public static Map<String,List<ExpenseRecord>> groupByDisplayDate(List<ExpenseRecord> records){
Map<String,List<ExpenseRecord>> groupedRecords=new LinkedHashMap<>();

for(ExpenseRecord record:sortByDateDescending(records))
{
String key=displayDate(record.getExpenseDate());

if(!groupedRecords.containsKey(key))
groupedRecords.put(key,new ArrayList<ExpenseRecord>());

groupedRecords.get(key).add(record);
}

return groupedRecords;
}

public static LocalDate weekStart(LocalDate referenceDate){
return referenceDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
}

public static String displayDate(LocalDate expenseDate){
return expenseDate==null ? "Date not specified" : expenseDate.format(DISPLAY_DATE);
}

public static String displayMonth(YearMonth month){
return month.format(DISPLAY_MONTH);
}

public static String formatAmount(double amount){
return String.format(Locale.US,"%.2f",amount);
}
}
