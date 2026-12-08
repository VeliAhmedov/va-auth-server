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

