package util;

import service.PortfolioManager;

import java.io.*;

public class DataManager {


    private static final String FILE =
            "portfolio.dat";


    public static void save(
            PortfolioManager manager
    ){

        try{

            ObjectOutputStream out =
                    new ObjectOutputStream(
                            new FileOutputStream(FILE)
                    );


            out.writeObject(manager);

            out.close();


        }catch(Exception e){

            e.printStackTrace();
        }

    }



    public static PortfolioManager load(){

        try{

            ObjectInputStream in =
                    new ObjectInputStream(
                            new FileInputStream(FILE)
                    );


            PortfolioManager manager =
                    (PortfolioManager)
                            in.readObject();


            in.close();


            return manager;


        }catch(Exception e){

            return new PortfolioManager();
        }
    }

}