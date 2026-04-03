# Computer_Network_2023
My solutions to the 2023 Computer Network (ENE4019) assignments at Hanyang University.  
They may contain errors.  

## Project 0: TCP socket programming
Implement TCP server / client using JAVA

## Project 1: Web server
Implement a web server based on HTTP 1.1.  
Not all functions defined in HTTP is implemented.  
The server makes response to the GET requests.  
Five response messages, [200 OK, 400 BAD_REQUEST, 403 FORBIDDEN, 404 NOT_FOUND, 500 INTERNAL_SERVER_ERROR, 505 HTTP_VERSION_NOT_SUPPORTED] are supported.  
Also, in response message header line, content-length and content-type lines are supported. 

## Project 2: Web client
Implement a web client based on HTTP 1.1.  
Client can request GET or POST, and get response.  
Also, client support GET to image file(jpg).  

## Interoperability test
Using the server/client from previous projects, check it works.  
However, the server must support POST to check whether client POST function works, so server code was modified to support POST.  


