import java.util.Date;

/** Entry point for news search. */
public class App {

    public static void main(String[] args)
    {
        DataBase dataBase = new DataBase();
        dataBase.generateNewSearch();

        System.out.println("New search created");
        System.out.println("search id: "+dataBase.getLastSearchID());
         Date date = new Date(dataBase.getLastSearchDate().getTime());
        System.out.println("search date: "+date);
        System.exit(0);

    }

}
