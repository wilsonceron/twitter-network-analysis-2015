/** Represent a geographic place. */
public class Place {

    private String id;
    private String place_type;
    private String name;
    private String full_name;
    private String country;
    private String country_code;
    private String url;
    private String coordinates_type;
    private String coordinates;

    public  Place(String id)
    {
        this.id = id;

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(String coordinates) {
        this.coordinates = coordinates;
    }

    public String getPlace_type() {
        return place_type;
    }

    public void setPlace_type(String place_type) {
        this.place_type = place_type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getCoordinates_type() {
        return coordinates_type;
    }

    public void setCoordinates_type(String coordinates_type) {
        this.coordinates_type = coordinates_type;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getFull_name() {
        return full_name;
    }

    public void setFull_name(String full_name) {
        this.full_name = full_name;
    }

    public String showLocation()
    {
        return "Id: "+id+"Coordinates_type: "+coordinates_type+"Coordinates"+coordinates+"\nPlace_type: "+place_type+"\nName: "+name+"\nCountry_code:"+country_code+"\nUrl: "+url+"\nCountry: "+country+"\nFull name: "+full_name;
    }

}
