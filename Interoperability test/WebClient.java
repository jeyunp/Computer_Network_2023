import java.io.*;
import java.net.*;
import java.util.*;
public final class WebClient {
    public static void main(String argv[]) throws Exception {
        int timeout = 10000000;
        String method;
        String urlString;
        String charset = "UTF-8";
        String returnMessage;
        String data;

        Scanner scanner = new Scanner(System.in);

        while(true){
            System.out.println("Select Method: GET or POST\n");
            method = scanner.next();
            if(method.equals("GET")){
                System.out.println("Insert URL:");
                urlString = scanner.next();
                returnMessage = getWebContentByGet(urlString, charset, timeout);
                System.out.println(returnMessage);
            } else if(method.equals("POST")){
                System.out.println("Insert URL:");
                urlString = scanner.next();
                System.out.println("Insert data:");
                data = scanner.next();
                returnMessage =  getWebContentByPost(urlString, data, charset, timeout);
                System.out.println(returnMessage);
            }
            else{
                System.out.println("Wrong method\n");
            }
        }

    }

    public static String getWebContentByGet(String urlString, final String charset, int timeout) throws IOException {
        if(urlString == null || urlString.length() ==0) {
            return null;
        }
        urlString = (urlString.startsWith("http://") || urlString.startsWith("https://")) ?urlString : ("http://"+urlString).intern();
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("User-Agent", "Some string");
        conn.setRequestProperty("Accept", "text/html");
        
        
        conn.setConnectTimeout(timeout);

        /*try {
            if(conn.getResponseCode() != HttpURLConnection.HTTP_OK){
                return null;
            }
        } catch(IOException e) {
            e.printStackTrace();
            return null;
        }*/
        InputStream input = conn.getInputStream();

        if(urlString.endsWith("jpg")){
            FileOutputStream fos = new FileOutputStream(new File("picture.jpg"));
            byte[] buffer = new byte[1000000];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
            return "GET jpg";
        }
        
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, charset));
        String line = null;
        StringBuffer sb = new StringBuffer();
        while((line = reader.readLine()) != null) {
            sb.append(line).append("\r\n");
        }
        if (reader != null){
            reader.close();
        }
        if (conn != null){
            conn.disconnect();
        }

        

        return sb.toString();
    }

    public static String getWebContentByPost(String urlString, String data, final String charset, int timeout) throws IOException {
        if(urlString == null || urlString.length() ==0) {
            return null;
        }
        urlString = (urlString.startsWith("http://") || urlString.startsWith("https://")) ?urlString : ("http://"+urlString).intern();
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        conn.setDoOutput(true);
        conn.setDoInput(true);
        conn.setRequestMethod("POST");

        conn.setUseCaches(false);
        conn.setInstanceFollowRedirects(true);

        conn.setRequestProperty("Content-Type", "text/xml;charset=UTF-8");

        conn.setRequestProperty("User-Agent", "Some string");

        conn.setRequestProperty("Accept", "text/xml");
        conn.setConnectTimeout(timeout);
        conn.connect();
        DataOutputStream out = new DataOutputStream(conn.getOutputStream());

        byte[] content = data.getBytes("UTF-8");

        out.write(content);
        out.flush();
        out.close();

        try {
            if(conn.getResponseCode() != HttpURLConnection.HTTP_OK){
                return null;
            }
        } catch(IOException e) {
            e.printStackTrace();
            return null;
        }
        InputStream input = conn.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, charset));
        String line = null;
        StringBuffer sb = new StringBuffer();
        while((line = reader.readLine()) != null) {
            sb.append(line).append("\r\n");
        }
        if (reader != null){
            reader.close();
        }
        if (conn != null){
            conn.disconnect();
        }
        return sb.toString();
    }

}
