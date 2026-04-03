public class UserRecord {

private final String username;
private final String email;
private final String phone;
private final String password;

public UserRecord(String username,String email,String phone,String password){
this.username=clean(username);
this.email=clean(email).toLowerCase();
this.phone=clean(phone);
this.password=clean(password);
}

public static UserRecord fromLine(String line){
if(line==null || line.trim().isEmpty())
return null;

String[] parts=line.split(",",-1);
if(parts.length<4)
return null;

return new UserRecord(parts[0],parts[1],parts[2],parts[3]);
}

public String getUsername(){
return username;
}

public String getEmail(){
return email;
}

public String getPhone(){
return phone;
}

public String getPassword(){
return password;
}

public String toLine(){
return username+","+email+","+phone+","+password;
}

public boolean matchesIdentifier(String identifier){
String value=clean(identifier);
if(value.isEmpty())
return false;

String storedPhone=normalizePhone(phone);
String inputPhone=normalizePhone(value);

return username.equalsIgnoreCase(value)
|| email.equalsIgnoreCase(value)
|| (!storedPhone.isEmpty() && !inputPhone.isEmpty() && storedPhone.equals(inputPhone));
}

public boolean hasUsername(String value){
return username.equalsIgnoreCase(clean(value));
}

public boolean hasEmail(String value){
String emailValue=clean(value).toLowerCase();
return !emailValue.isEmpty() && email.equalsIgnoreCase(emailValue);
}

public boolean hasPhone(String value){
String phoneValue=normalizePhone(value);
return !phoneValue.isEmpty() && normalizePhone(phone).equals(phoneValue);
}

public static String normalizePhone(String value){
String text=clean(value);
StringBuilder digits=new StringBuilder();

for(int i=0;i<text.length();i++)
{
char ch=text.charAt(i);
if(Character.isDigit(ch))
digits.append(ch);
}

return digits.toString();
}

private static String clean(String value){
return value==null ? "" : value.trim().replace(',',' ');
}
}
