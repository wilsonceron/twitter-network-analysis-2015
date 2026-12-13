import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

/** Coordinate worker threads and pending files. */
public class ThreadManager {

    private int listSize;
    private FileWriter fw;
    private int search_id;
    private ArrayList<String> csvList;
    private int maxThreadsNumber =10;
    public ThreadManager()
    {
        csvList = new ArrayList<String>();

    }
    public void setListSize(int listSize) {

        this.listSize= listSize;

    }

    public void setSearch_id(int search_id) {

        this.search_id =search_id;
    }

    public void addUser(ArrayList<Long> userFollowers) {

        int i  = (int) (long)  userFollowers.remove(0);
        Long user_id = userFollowers.remove(0);

        String csvFile =createCsvFile(user_id,userFollowers);

        csvList.add(csvFile);

        System.out.println("Active threads number: "+(Thread.activeCount()-1));

        if(Thread.activeCount() <= 1 + maxThreadsNumber && !csvList.isEmpty())
        {
            System.out.println("Making new Thread...");
            System.out.println("\n idList: "+i+"/"+listSize+" user: "+user_id);

            String activeFile = csvList.remove(0);

            DbThread dbThread = new DbThread();
            dbThread.setParams(search_id, user_id.toString(),i, listSize,userFollowers);
            dbThread.addCsv(activeFile);

            Thread threadsaveRelationShip = new Thread(dbThread);
            threadsaveRelationShip.start();
        }
        else
        {
            System.out.println("Thread limits! \n idList: "+i+"/"+listSize+" putting csvFile: "+csvFile +"in the queue of user: "+user_id);

        }
        System.out.println("Active threads number: "+ (Thread.activeCount()-1));

    }

    /** Prepare a batch for the PostgreSQL COPY operation. */
    private String createCsvFile(Long user_id, ArrayList<Long> userFollowers) {

        File file = null;
        String STORAGE_DIR = System.getProperty("java.io.tmpdir");

        System.out.println("Search_id = "+search_id+" user_id= "+user_id);

            file = new File(STORAGE_DIR,"FollowerList_"+ user_id+"_"
                    + System.currentTimeMillis() + ".csv");
            try {
                System.out.println("Writing to " + file.getAbsolutePath());
                fw = new FileWriter(file);
                for (Long follower_id : userFollowers)
                {
                    fw.write(search_id+","+ user_id+","+follower_id+"\n");

                }
                 fw.close();
                 return file.getAbsolutePath();

            } catch (IOException e) {

                System.out.println("Could not create file");
                System.exit(1);
            }
            return STORAGE_DIR;

    }

}
