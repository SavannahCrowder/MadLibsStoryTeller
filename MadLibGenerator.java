import java.io.IOException;
import java.util.Iterator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
/**
 * Mad Lib Generator that uses ChatGPT to make a story with blanks. User is asked to
 * fill in the blanks (inside [ ]), and then the story is printed with their answers
 * in green.
 *  @author Savannah Crowder
 *  @version 1.0.1 September 30, 2024
 */

public class MadLibGenerator {
    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";

    public static void main(String[] args) throws IOException {
        System.out.println("*** ChatGPT Mad Lib Generator ***");

        //Hardcoded Mad Lib for initial testing
        //String madLibStory = "Once upon a time, a [adjective] [animal] decided to [verb] to the [place]. " + "Along the way, it found a [adjective] [object] and made a new friend named [person's name]. " + "Together, they [verb] all day and had a [adjective] adventure.";

        //Request to ChatGPT API
        String madLibStory = ChatGPTInterface.generateChatGPTResponse("Generate a short Mad Lib story with lowercase brackets for fill-ins. Respond only with the story text, no introductions or explanations. Do not include quotation marks.");

        //Regex to find everything inside brackets
        Pattern pattern = Pattern.compile("\\[(.+?)\\]");
        Matcher matcher = pattern.matcher(madLibStory);

        //List to hold the prompts e.g. (verb, place, object...etc)
        MyList<String> promptList = new MyLinkedList<>();
        while (matcher.find()) {
            promptList.add(matcher.group(1));
        }

        //Prompt User for response
        MyList<String> responseList = new MyLinkedList<>();
        Iterator<String> promptIter = promptList.iterator();
        java.util.Scanner scanner = new java.util.Scanner(System.in); // OK because not banned

        while (promptIter.hasNext()) {
            String prompt = promptIter.next();
            System.out.print("Enter your response for '" + prompt + "': ");
            System.out.flush();
            String response = scanner.nextLine();
            responseList.add(response);
        }

        //Replace prompts for the users responses
        StringBuilder builder = new StringBuilder();
        Iterator<String> promptIter2 = promptList.iterator();
        Iterator<String> responseIter = responseList.iterator();
        int lastIndex = 0;

        while (promptIter2.hasNext() && responseIter.hasNext()) {
            String placeholder = promptIter2.next();
            String response = responseIter.next();

            //Find position in current placeholder
            int start = madLibStory.indexOf("[" + placeholder + "]", lastIndex);
            if (start == -1) continue;

            //Append text before placeholder than insert user response in green
            builder.append(madLibStory, lastIndex, start);
            builder.append(GREEN).append(response).append(RESET);

            //Move index past the replaced placeholder
            lastIndex = start + placeholder.length() + 2;
        }
        //Append remainder after the last replacement
        builder.append(madLibStory.substring(lastIndex));

        System.out.println(builder.toString());
    }

    static class ChatGPTInterface {
        public static String generateChatGPTResponse(String prompt) throws IOException {
            String urlString = "https://us.api.openai.com/v1/chat/completions";
            //Place valid API key here
            String apiKey = "PlaceAPIkeyHere";
            String model = "gpt-4.1";
            try {
                java.net.URL url = java.net.URI.create(urlString).toURL();
                java.net.HttpURLConnection connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Authorization", "Bearer " + apiKey);
                connection.setRequestProperty("Content-Type", "application/json");
                String body = "{\"model\": \"" + model +
                        "\", \"messages\": [{\"role\": \"user\", \"content\": \"" +
                        prompt + "\"}]}";
                connection.setDoOutput(true);
                java.io.OutputStreamWriter writer = new java.io.OutputStreamWriter(connection.getOutputStream());
                writer.write(body); writer.flush(); writer.close();
                java.io.BufferedReader br = new java.io.BufferedReader(
                        new java.io.InputStreamReader(connection.getInputStream()));
                String line; StringBuilder response = new StringBuilder();
                while ((line = br.readLine()) != null) response.append(line);
                br.close();
                return extractMessageFromJSONResponse(response.toString());
            } catch (IOException e) {
                throw new IOException("Cannot connect to ChatGPT at " + urlString + ".");
            }
        }
        private static String extractMessageFromJSONResponse(String response) {
            int start = response.indexOf("content") + 11;
            return response.substring(start, response.indexOf("\"", start));
        }
    }
}
