package my.developed.application.electricitybillcalculator.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ElectricityDao {
    @Insert
    void insert(Electricity electricity);
    @Update
    void update(Electricity electricity);
    @Delete
    void delete(Electricity electricity);
    @Query("SELECT * FROM electricity")
    LiveData<List<Electricity>> getAll();
    @Query("SELECT * FROM electricity WHERE id = :id")
    Electricity getById(int id);
}
