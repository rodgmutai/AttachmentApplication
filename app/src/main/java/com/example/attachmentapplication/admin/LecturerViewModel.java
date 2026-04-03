package com.example.attachmentapplication.admin;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

public class LecturerViewModel extends ViewModel {

    private LecturerRepository lecturerRepository;
    private LiveData<List<LecturerData>> allLecturers;
    private MutableLiveData<List<StudentData>> selectedStudents;

    public LecturerViewModel() {
        lecturerRepository = new LecturerRepository();
        allLecturers = lecturerRepository.getAllLecturers();
        selectedStudents = new MutableLiveData<>();
    }

    public LiveData<List<LecturerData>> getLecturerList() {
        return allLecturers;
    }

    public LiveData<List<StudentData>> getSelectedStudents() {
        return selectedStudents;
    }

    public void updateSelectedStudents(List<StudentData> students) {
        selectedStudents.setValue(students);
    }
}
