package com.xdinglu.service;

import com.xdinglu.dto.RepairRequest;
import com.xdinglu.entity.Repair;
import com.xdinglu.repository.RepairRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RepairService {

    private final RepairRepository repairRepository;
    private final EmailService emailService;

    public void submit(RepairRequest request) {
        Repair repair = Repair.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .deviceModel(request.getDeviceModel())
                .purchaseDate(request.getPurchaseDate())
                .description(request.getDescription())
                .build();

        repairRepository.save(repair);
        log.info("报修已保存: id={}, name={}", repair.getId(), repair.getName());

        try {
            emailService.sendRepairNotification(
                    repair.getName(), repair.getPhone(), repair.getDeviceModel(),
                    repair.getPurchaseDate() != null ? repair.getPurchaseDate().toString() : null,
                    repair.getDescription());
        } catch (Exception e) {
            log.error("发送报修邮件异常: {}", e.getMessage());
        }
    }
}
