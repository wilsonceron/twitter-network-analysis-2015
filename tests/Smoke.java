import proxy.MyProxy;
import java.nio.file.Files;
import java.nio.file.Path;

public class Smoke {
    public static void main(String[] args) throws Exception {
        float meters = App.distanceInMeters(0, 0, 0, 1);
        if (Math.abs(meters - 111195) > 2) throw new AssertionError("Distance");
        int count = 0;
        for (String line : Files.readAllLines(Path.of("examples/messages.tsv"))) {
            String message = line.split("\t", 2)[1];
            Tweet tweet = new Tweet(Integer.toString(++count));
            tweet.setText(message);
            tweet.setLang("en");
            if (!message.equals(tweet.getText()) || !"en".equals(tweet.getLang()))
                throw new AssertionError("Message fields");
        }
        if (count != 6) throw new AssertionError("Fixture size");
        MyProxy proxy = new MyProxy("localhost", 8080, "sample-user", "sample-value");
        if (proxy.toString().contains("sample-")) throw new AssertionError("Proxy disclosure");
        System.out.println("Distance, synthetic messages and proxy redaction passed");
    }
}
