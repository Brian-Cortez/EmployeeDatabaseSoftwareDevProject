package employeemanagement;


public class SqlDatabase extends BaseDatabase{
    public static SqlDatabase instance;

    public static SqlDatabase getInstance() 
    {
        if(instance == null) {
            instance = new SqlDatabase();
        }
        
        return instance;
    }
    
}


