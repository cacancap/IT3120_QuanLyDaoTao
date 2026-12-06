package vn.edu.it3120.registration.application.rules;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import vn.edu.it3120.registration.domain.entities.RegistrationPeriod;
import vn.edu.it3120.registration.domain.model.ValidationContext;
import vn.edu.it3120.registration.domain.model.ValidationResult;

import java.time.format.DateTimeFormatter;

@Component
@Order(1)
public class PeriodOpenRule implements IRegistrationRule {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    @Override
    public String getRuleCode() {
        return "QT01";
    }

    @Override
    public ValidationResult validate(ValidationContext context) {
        RegistrationPeriod period = context.period();
        if (period.isFinalized()) {
            return ValidationResult.fail(
                    "QT08",
                    "Đợt đăng ký " + period.getPeriodId() + " đã chốt chính thức (chỉ đọc), không thể thay đổi kết quả."
            );
        }
        if (!period.isOpen(context.requestedAt())) {
            return ValidationResult.fail(
                    "QT01",
                    String.format("Ngoài thời hạn mở cổng đợt %s (Mở từ %s đến %s, trạng thái: %s).",
                            period.getPeriodId(),
                            period.getOpenAt().format(FMT),
                            period.getCloseAt().format(FMT),
                            period.getStatus())
            );
        }
        return ValidationResult.ok();
    }
}
