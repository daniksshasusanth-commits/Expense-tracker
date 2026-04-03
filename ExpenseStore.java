import java.io.*;
import java.util.*;
import javax.servlet.ServletContext;

public final class ExpenseStore {

private ExpenseStore(){
}

public static File getDataFile(ServletContext context,String fileName) throws IOException{
String path=context.getRealPath("/"+fileName);
File file;

if(path==null)
{
File dir=new File(System.getProperty("user.home"),"expense-tracker");
if(!dir.exists())
dir.mkdirs();
file=new File(dir,fileName);
}
else
{
file=new File(path);
}

File parent=file.getParentFile();
if(parent!=null && !parent.exists())
parent.mkdirs();

if(!file.exists())
file.createNewFile();

return file;
}

public static File getExpensesFile(ServletContext context) throws IOException{
return getDataFile(context,"expenses.txt");
}

public static List<ExpenseRecord> loadExpenses(ServletContext context,String defaultUser) throws IOException{
List<ExpenseRecord> records=new ArrayList<>();

try(BufferedReader reader=new BufferedReader(new FileReader(getExpensesFile(context))))
{
String line;
int lineNumber=0;

while((line=reader.readLine())!=null)
{
lineNumber++;
ExpenseRecord record=ExpenseRecord.fromLine(line,defaultUser,lineNumber);
if(record!=null)
records.add(record);
}
}

return records;
}

public static void saveExpenses(ServletContext context,List<ExpenseRecord> records) throws IOException{
try(FileWriter writer=new FileWriter(getExpensesFile(context)))
{
for(ExpenseRecord record:records)
writer.write(record.toLine()+"\n");
}
}
}
