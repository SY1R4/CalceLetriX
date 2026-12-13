package my.developed.application.electricitybillcalculator.model;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import my.developed.application.electricitybillcalculator.data.AppDatabase;
import my.developed.application.electricitybillcalculator.data.Electricity;
import my.developed.application.electricitybillcalculator.data.ElectricityDao;

public class ElectricityViewModel extends AndroidViewModel {
    private final ElectricityDao electricityDao;
    private final LiveData<List<Electricity>> allElectricity;
    private final ExecutorService executorService;

    public ElectricityViewModel(@NonNull Application application) {
        super(application);
        AppDatabase database = AppDatabase.getInstance(application);
        electricityDao = database.electricityDao();
        allElectricity = electricityDao.getAll();
        executorService = Executors.newSingleThreadExecutor();
    }

    public LiveData<List<Electricity>> getAllElectricity() {
        return allElectricity;
    }

    public void insert(Electricity electricity) {
        executorService.execute(() -> electricityDao.insert(electricity));
    }

    public void update(Electricity electricity) {
        executorService.execute(() -> electricityDao.update(electricity));
    }

    public void delete(Electricity electricity) {
        executorService.execute(() -> electricityDao.delete(electricity));
    }
}

