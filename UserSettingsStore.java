import java.io.*;
import java.util.*;
import javax.servlet.ServletContext;

public final class UserSettingsStore {

private UserSettingsStore(){
}

public static List<UserSettings> loadSettings(ServletContext context) throws IOException{
List<UserSettings> settingsList=new ArrayList<>();

try(BufferedReader reader=new BufferedReader(new FileReader(getSettingsFile(context))))
{
String line;

while((line=reader.readLine())!=null)
{
UserSettings settings=UserSettings.fromLine(line);
if(settings!=null)
settingsList.add(settings);
}
}

return settingsList;
}

public static UserSettings loadForUser(ServletContext context,String requestedUser) throws IOException{
String user=normalizeUser(requestedUser);

for(UserSettings settings:loadSettings(context))
{
if(settings.matchesUser(user))
return settings;
}

return new UserSettings(user,0,false,false);
}

public static void saveForUser(ServletContext context,UserSettings updatedSettings) throws IOException{
List<UserSettings> allSettings=loadSettings(context);
List<UserSettings> savedSettings=new ArrayList<>();
boolean replaced=false;

for(UserSettings settings:allSettings)
{
if(settings.matchesUser(updatedSettings.getUser()))
{
savedSettings.add(updatedSettings);
replaced=true;
}
else
{
savedSettings.add(settings);
}
}

if(!replaced)
savedSettings.add(updatedSettings);

saveSettings(context,savedSettings);
}

public static void removeForUser(ServletContext context,String requestedUser) throws IOException{
String user=normalizeUser(requestedUser);
List<UserSettings> savedSettings=new ArrayList<>();

for(UserSettings settings:loadSettings(context))
{
if(!settings.matchesUser(user))
savedSettings.add(settings);
}

saveSettings(context,savedSettings);
}

private static File getSettingsFile(ServletContext context) throws IOException{
return ExpenseStore.getDataFile(context,"settings.txt");
}

private static void saveSettings(ServletContext context,List<UserSettings> settingsList) throws IOException{
try(FileWriter writer=new FileWriter(getSettingsFile(context)))
{
for(UserSettings settings:settingsList)
writer.write(settings.toLine()+"\n");
}
}

private static String normalizeUser(String value){
String user=value==null ? "" : value.trim().replace(',',' ');
return user.isEmpty() ? "admin" : user;
}
}
