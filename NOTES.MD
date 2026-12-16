Client is app that use auth server

RegisteredClient is main interface used here:
.clientId("demo-client")
.clientName("Demo Client")
.clientSecret(encoder.encode("secret"))

id is id of app, name like username of that app and secret is password for it

for: /oauth2/authorize?client_id=demo-client&...
Demo Client|
Confidential client · Port 8080
- Client ID: demo-client
- Client secret: Yes
- Grant: Authorization Code

auth server determine:
Does this client exist?
Is it allowed to use authorization code?
Which redirect URIs are permitted?
Which scopes can it request?
Does it require PKCE?
Does it require user consent?
How must the client authenticate?

all info needed got from via RegisteredClient
RegisteredClient client = clients.findByClientId("demo-client");

UserEntity -> person registered in your application
RegisteredClient -> An application registered with your authorization server

---------------------------------------------------------------------------------

PS D:\va-auth-server> keytool -genkeypair -alias auth-key -keyalg RSA -keysize 2048 -validity 3650 -storetype PKCS12 -keystore keys/auth.p12 -dname "CN=va-auth-server"
Enter keystore password:
Re-enter new password: 

-------------------------------------------

overall registration flow:

          User opens /register
(RegisterController returns register.html)
                   ↓
            User submits form
(RegisterRequest is populated and @Valid runs)
                     ↓
        RegisterController → UserService
(Checks password confirmation, policy, username, and email)
                     ↓
          PasswordEncoder + UserRepository
(Hashes password and saves UserEntity with USER role)
                     ↓
          Redirect to /login?registered
(User can now authenticate through Spring Security)