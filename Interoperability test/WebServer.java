import java.io.*;
import java.net.*;
import java.util.*;
public final class WebServer {
    public static void main(String argv[]) throws Exception {
        int port = 6789;										//Server TCP port number;
		ServerSocket welcomeSocket = new ServerSocket(port);
		
		while(true) {						//One thread for each connection
			Socket connectionSocket = welcomeSocket.accept();
            Thread t = new Thread(new HttpRequest(connectionSocket));
            t.start();
		}
    }
}

enum StatusCode {
    OK, ACCEPTED, BAD_REQUEST, FORBIDDEN, NOT_FOUND, HTTP_VERSION_NOT_SUPPORTED, INTERNAL_SERVER_ERROR
}

final class HttpRequest implements Runnable{
    final static String CRLF = "\r\n";
    final static String HTTP_VERSION = "1.1";
    final static String DEFAULT_CONTENT_TYPE = "application/octet-stream";
    //final static String Content_Length="";
    final static int BUFFER_IN_SIZE = 100000;
    final static int BUFFER_OUT_SIZE = 100000;
    final static Properties CONTENT_TYPES = new Properties();
    final static EnumMap<StatusCode, String> SCODES = new EnumMap<StatusCode, String>(StatusCode.class);

    static {
        CONTENT_TYPES.setProperty("html", "text/html");
        CONTENT_TYPES.setProperty("jpg", "image/jpg");

        SCODES.put(StatusCode.OK, "200");
        SCODES.put(StatusCode.ACCEPTED, "202");
        SCODES.put(StatusCode.BAD_REQUEST, "400");
        SCODES.put(StatusCode.FORBIDDEN, "403");
        SCODES.put(StatusCode.NOT_FOUND, "404");
		SCODES.put(StatusCode.INTERNAL_SERVER_ERROR, "500");
        SCODES.put(StatusCode.HTTP_VERSION_NOT_SUPPORTED, "505");
    }

    StatusCode code;
    Socket socket;
    File requestedFile;

    public HttpRequest(Socket socket) throws Exception {
        this.socket = socket;
        this.code = null;
        this.requestedFile = null;
    }

    public void run() {
        try {
            processRequest();
        } catch(Exception e){
            System.out.println(e);
        }
    }

	//handles request
    private void processRequest() throws Exception{
        InputStreamReader is = new InputStreamReader(socket.getInputStream());
        DataOutputStream os = new DataOutputStream(socket.getOutputStream());
        FileInputStream fis = null;							//for internal file reading
        BufferedReader br = new BufferedReader(is);
        
        try{
            //Display reqest line
            String requestLine = br.readLine();
            System.out.println();
            System.out.println(requestLine);
            String errorMsg = parseRequestLine(requestLine);			//Read and decode request line

            //Display header line
            String headerLine = null;
            while ((headerLine = br.readLine()).length()!=0){
                System.out.println(headerLine);
            }
            
            if(errorMsg == null) {
                try {
                    fis = new FileInputStream(requestedFile);					//open requested file.
                }catch(FileNotFoundException e){
                    System.out.println("FileNotFoundException while openinf file inputStream");
                    e.printStackTrace();
                    code = StatusCode.NOT_FOUND;
                }
            }else {
                System.out.println();
                System.out.println(errorMsg);
            }
            sendResponseMessage(fis, os);				//send response message.
        }finally {								//close streams.
			if(os != null)		
				os.close();
			if(br != null)
				br.close();
			if(fis != null)
				fis.close();
		}
		socket.close();
    }
    private void sendResponseMessage(FileInputStream fis, DataOutputStream os) throws Exception {
		// TODO Auto-generated method stub
    	
    	String statusLine = "HTTP/" + HTTP_VERSION + " " + SCODES.get(code) + " ";						//make HTTP respnse statusline: version/statuscode/statusline
    	String entityBody = "<HTML>" + CRLF + " <HEAD><TITLE>?</TITLE></HEAD>" + CRLF + " <BODY>?</BODY>"+ CRLF;
    	
    	String message;
    	switch(code) {
    	
    	case OK:
    		message = "OK";
    		break;
    	case ACCEPTED:
    		message = "ACCEPTED";
    		break;
    	case BAD_REQUEST:
    		message = "BAD REQUEST";
    		break;
    	case FORBIDDEN:
    		message = "FORBIDDEN";
    		break;
    	case NOT_FOUND:
    		message = "NOT_FOUND";
    		break;
    	case HTTP_VERSION_NOT_SUPPORTED:
    		message = "HTTP_VERSION_NOT_SUPPORTED";
    		break;
    		
    	case INTERNAL_SERVER_ERROR:
    		message = "INTERNAL_SERVER_ERROR";
    		break;
    	default:
    		message = "empty";    		
    	}
    	
    	statusLine =statusLine + message;					//Add statuscode and version
    	if((code != StatusCode.OK)||(code != StatusCode.ACCEPTED))
    		entityBody = entityBody.replaceAll("\\?", message + " - sent by Student;s Webserver");
    	
    	System.out.println("StatusLine : "+ statusLine);
    	System.out.println("entityBody : "+ CRLF + entityBody);

    	// send the status line.
    	os.writeBytes(statusLine + CRLF);

    	//Construct and the header lines
    	sendHeaderLines(os);
    	os.writeBytes(CRLF);
    	
    	if(code == StatusCode.OK) {
    		System.out.println("sending request file to Client...");
    		sendBytes(fis, os);
    	}else if( code == StatusCode.ACCEPTED){
    		System.out.println("sended request file to Client(POST)");
    	}
    	else {
    		System.out.println("sending error message to Client...");
    		os.writeBytes(entityBody);
    	}
	}
    
	//Send header lines
    private void sendHeaderLines(DataOutputStream os) throws Exception{
    	StringBuffer headerLines = new StringBuffer();
    	
    	String contentTypeLine = "Content-Type: ";
    	String contentLength = "Content-Length: ";
    	System.out.println("code "+ code);
    	
    	switch (code) {
    	case OK:
    		contentLength += requestedFile.length() + CRLF;
    		contentTypeLine += contentType(requestedFile.getName()) + CRLF;
    		
    		break;
    	default:
    		contentTypeLine += "text/html" + CRLF;
    	}
		//Send contentLength and contentType
        headerLines.append(contentLength);
    	headerLines.append(contentTypeLine);
    	os.writeBytes(headerLines.toString());
    }

	private String parseRequestLine(java.lang.String requestLine) {
		// TODO Auto-generated method stub
    	System.out.println();
    	System.out.println("Received HTTP request: ");
    	System.out.println(requestLine);
    	StringTokenizer tokens = new StringTokenizer(requestLine);
    	if(tokens.countTokens() != 3) {
    		code = StatusCode.NOT_FOUND;
    		return "Request line malformed. Returning BAD NOT FOUND.";
    	}
    	
    	String method = tokens.nextToken().toUpperCase();
    	String fileName = tokens.nextToken();    	
    	
        System.out.println("file name: "+fileName);

        fileName = "./" + fileName;				//file is with same dirctory with server.
        File file = new File(fileName);
        
        if(!file.exists()) {
        	code = StatusCode.NOT_FOUND;
        	return "File not FOUND";        	
        }
        if(!file.canRead()) {
        	code = StatusCode.FORBIDDEN;
        	return "File is not Readdable";    
        }
        
        if(file.isDirectory()) {
        	File[] list = file.listFiles(new FilenameFilter() {
        		public boolean accept(File dir, String f) {
        			if(f.equalsIgnoreCase("index.html"))
        				return true;
        			return false;
        		}
        	});
        	if(list == null || list.length == 0) {
        		code = StatusCode.NOT_FOUND;
        		return "File not FOUND";
        	}
        	else if(list.length != 1){
        		code = StatusCode.INTERNAL_SERVER_ERROR;
            	return "found more than one file";	
        	}
        	file = list[0];
        }
        
        requestedFile = file;
        String version = tokens.nextToken().toUpperCase();
        if(version.equals("HTTP/1.0")) {
        	code = StatusCode.BAD_REQUEST;
        	return "HTTP Version String is malformed.";	
        }
        if(!version.matches("HTTP/([1-9][0-9.]*)")) {
        	code = StatusCode.BAD_REQUEST;
        	return "HTTP Version String is malformed.";
        }
        if(!version.equals("HTTP/1.0") && !version.equals("HTTP/1.1") ) {
        	code = StatusCode.HTTP_VERSION_NOT_SUPPORTED;
        	return "HTTP Version is not supported.";
        }
        
        if(method.equals("POST")) {
        	code = StatusCode.ACCEPTED;
        	return null;
        }
        
        code = StatusCode.OK;    	
    	return null;
	}
	
    
	//Send response with bytes
    private static void sendBytes(FileInputStream fis, 
				  OutputStream os) throws Exception {
		// Construct a 1K buffer to hold bytes on their way to the socket.
		byte[] buffer = new byte[BUFFER_OUT_SIZE];
		int bytes = 0;
		
		// Copy requested file into the socket's output stream.
		while ((bytes = fis.read(buffer)) != -1) {
		    os.write(buffer, 0, bytes);
		}
    }

	//Finde contentType -> by extension
    private static String contentType(String fileName) {
		String fname = fileName.toLowerCase();
		int lastdot = fname.lastIndexOf(".");
		if( (lastdot != -1) && (lastdot != fname.length() -1) ) {
			System.out.println("type : "+CONTENT_TYPES.getProperty(fname.substring(lastdot + 1) ));
			return CONTENT_TYPES.getProperty(fname.substring(lastdot + 1), DEFAULT_CONTENT_TYPE);
		}
		
		return DEFAULT_CONTENT_TYPE;
    }

}
