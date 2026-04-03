import java.io.*;
import java.util.*;
import javax.servlet.ServletContext;

public final class UserStore {

private UserStore(){
}

public static File getUsersFile(ServletContext context) throws IOException{
String path=context.getRealPath("/users.txt");
File file;

if(path==null)
{
File dir=new File(System.getProperty("user.home"),"expense-tracker");
if(!dir.exists())
dir.mkdirs();
file=new File(dir,"users.txt");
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

public static List<UserRecord> loadUsers(ServletContext context) throws IOException{
List<UserRecord> users=new ArrayList<>();

try(BufferedReader reader=new BufferedReader(new FileReader(getUsersFile(context))))
{
String line;

while((line=reader.readLine())!=null)
{
UserRecord user=UserRecord.fromLine(line);
if(user!=null)
users.add(user);
}
}

if(!containsDefaultAdmin(users))
{
users.add(new UserRecord("admin","admin@expense.local","9999999999","1234"));
saveUsers(context,users);
}

return users;
}

public static void saveUsers(ServletContext context,List<UserRecord> users) throws IOException{
try(FileWriter writer=new FileWriter(getUsersFile(context)))
{
for(UserRecord user:users)
writer.write(user.toLine()+"\n");
}
}

public static UserRecord findByIdentifier(ServletContext context,String identifier) throws IOException{
for(UserRecord user:loadUsers(context))
{
if(user.matchesIdentifier(identifier))
return user;
}

return null;
}

private static boolean containsDefaultAdmin(List<UserRecord> users){
for(UserRecord user:users)
{
if(user.hasUsername("admin"))
return true;
}

return false;
}
}
