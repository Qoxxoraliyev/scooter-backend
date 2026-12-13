package com.scooter_backend.service.nearest;

import com.scooter_backend.dto.nearest.NearestScooterArgs;
import com.scooter_backend.dto.nearest.NearestScooterResponse;
import com.scooter_backend.enums.ScooterStatus;
import com.scooter_backend.repository.ScooterRepository;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

@Service("nearestScooterFunction")
@Description("Berilgan latitude/longitude koordinataga eng yaqin, ishlatishga tayyor (ACTIVE) skuterni topadi: nomi, masofasi (metr) va batareya quvvati")
public class NearestScooterService implements Function<NearestScooterArgs, NearestScooterResponse> {

    private final ScooterRepository scooterRepository;

    public NearestScooterService(ScooterRepository scooterRepository) {
        this.scooterRepository = scooterRepository;
    }

    @Override
    public NearestScooterResponse apply(NearestScooterArgs args) {
        // Hozirda ijaraga olishga tayyor (AVAILABLE) skuterlarni qidiramiz
        List<Object[]> results = scooterRepository.findNearestScootersWithDistance(
                args.latitude(),
                args.longitude(),
                ScooterStatus.ACTIVE
        );

        // Agar birorta ham skuter topilmasa null qaytaramiz (AI buni o'zi tushunib oladi)
        if (results == null || results.isEmpty()) {
            return new NearestScooterResponse(
                    null, "Yaqin atrofda skuterlar topilmadi",
                    0.0, 0.0, 0.0, 0, "NOT_AVAILABLE"
            );
        }

        // Ro'yxat masofa bo'yicha ORDER BY qilingan, shuning uchun 0-indeksdagi eng yaqini bo'ladi
        Object[] nearestRow = results.get(0);


        // Query ustunlari: id, name, battery_level, status, loc_lat, loc_lon, distance
        Long id = ((Number) nearestRow[0]).longValue();
        String name = (String) nearestRow[1];
        Integer batteryLevel = ((Number) nearestRow[2]).intValue();
        String status = (String) nearestRow[3];
        double lat = ((Number) nearestRow[4]).doubleValue();
        double lon = ((Number) nearestRow[5]).doubleValue();
        double distanceMeters = ((Number) nearestRow[6]).doubleValue();

        return new NearestScooterResponse(
                id,
                name,
                lat,
                lon,
                Math.round(distanceMeters * 10.0) / 10.0, // Masofani 1 xonagacha yaxlitlash (masalan: 145.5 metr)
                batteryLevel,
                status
        );
    }
}