package com.ak.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface TotalDataInformaionSerivce {

public	ArrayList<Map<String, String>> getTotalVolumeByDistrictAndSubDistirct(String[] district, String[] subDistrict);

public ArrayList<Map<String, String>> getTotalFilesByDistrictAndSubDistrict(String[] district, String[] subDistrict);

public List<Object> getTotalDataInExcel(String[] district, String[] subDistrict);

}
