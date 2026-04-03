public class UserSettings {

private final String user;
private final double budgetLimit;
private final boolean budgetAlertsEnabled;
private final boolean weeklyReportEnabled;

public UserSettings(String user,double budgetLimit,boolean budgetAlertsEnabled,boolean weeklyReportEnabled){
this.user=clean(user);
this.budgetLimit=budgetLimit<0 ? 0 : budgetLimit;
this.budgetAlertsEnabled=budgetAlertsEnabled;
this.weeklyReportEnabled=weeklyReportEnabled;
}

public static UserSettings fromLine(String line){
if(line==null || line.trim().isEmpty())
return null;

String[] parts=line.split(",",-1);

if(parts.length<5 || !"v1".equalsIgnoreCase(parts[0].trim()))
return null;

try
{
return new UserSettings(parts[1],Double.parseDouble(parts[2].trim()),Boolean.parseBoolean(parts[3].trim()),Boolean.parseBoolean(parts[4].trim()));
}
catch(NumberFormatException ex)
{
return null;
}
}

public String getUser(){
return user;
}

public double getBudgetLimit(){
return budgetLimit;
}

public boolean hasBudgetLimit(){
return budgetLimit>0;
}

public boolean isBudgetAlertsEnabled(){
return budgetAlertsEnabled;
}

public boolean isWeeklyReportEnabled(){
return weeklyReportEnabled;
}

public boolean matchesUser(String requestedUser){
return user.equalsIgnoreCase(clean(requestedUser));
}

public String toLine(){
return "v1,"+user+","+budgetLimit+","+budgetAlertsEnabled+","+weeklyReportEnabled;
}

private static String clean(String value){
return value==null ? "" : value.trim().replace(',',' ');
}
}
