import java.io.File;
import java.util.ArrayList;

/** Load relationship batches into PostgreSQL. */
public class DbThread implements Runnable {

    private DataBase dataBase;
    private int search_id;
    private String user_id;
    private int i;
    private int size;
    private ArrayList<Long> userFriends;
    private String csvFilePath;

    public void setParams(int search_id, String user_id, int i, int size, ArrayList<Long> userFriends) {

        dataBase = new DataBase();
        this.search_id = search_id;
        this.user_id = user_id;
        this.i = i;
        this.size =size;
        this.userFriends =userFriends;

    }

    @Override
    public void run() {

        int size2=userFriends.size();
        System.out.println("List: user "+i+"/"+size+" FriendsList: Making relationShip of user: "+user_id+" with his "+size2+" friends");
        System.out.println("Active: File"+csvFilePath);

        if( userFriends.size() > 0  )
        {
            dataBase.copyIntoFriends(csvFilePath);
            dataBase.setFriends(search_id, Long.parseLong(user_id), true);
        }

        deleteCsvFile();
    }

    private void deleteCsvFile() {
        File file = new File(csvFilePath);

        if(file.delete()){
            System.out.println(file.getName() + " is deleted!");
        }else{
            System.out.println("Delete operation is failed.");
        }
    }

    public void addCsv(String csvFile) {

        this.csvFilePath = csvFile;

    }

}
