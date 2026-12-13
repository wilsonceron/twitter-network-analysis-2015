import java.util.Scanner;

/** Entry point for distance. */
public class App {

    private static Scanner input;

    public static void main(String[] args) {

        input = new Scanner(System.in);

        System.out.println("Enter the first latitude");
        float lat1 =  Float.parseFloat(input.nextLine());
        System.out.println();

        System.out.println("Enter the first longitude");
        float lon1 =  Float.parseFloat(input.nextLine());
        System.out.println();

        System.out.println("Enter the second latitude");
        float lat2 =  Float.parseFloat(input.nextLine());
        System.out.println();

        System.out.println("Enter the second longitude");
        float lon2 =  Float.parseFloat(input.nextLine());
        System.out.println();

        float distance = distanceInMeters( lat1, lon1,  lat2, lon2);

        System.out.println("Distance in meters: "+distance);

        System.exit(0);
    }

/** Apply the haversine formula to decimal degrees and return meters. */
    public static float distanceInMeters(float lat1,float lon1, float lat2, float lon2) {
          int R = 6371;
          float dLat = deg2rad(lat2-lat1);
          float dLon = deg2rad(lon2-lon1);
          float a = (float) (Math.sin(dLat/2) * Math.sin(dLat/2) +
            Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) *
            Math.sin(dLon/2) * Math.sin(dLon/2))
            ;
          float c = (float) (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a)));
          float d = R * c*1000;
          return d;
        }

        public static float deg2rad(float deg) {
          return (float) (deg * (Math.PI/180));
        }

}
