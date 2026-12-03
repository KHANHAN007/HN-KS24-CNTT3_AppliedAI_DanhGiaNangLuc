package vn.rikkei.jobmatch.job;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.jobmatch.common.BadRequestException;
import vn.rikkei.jobmatch.common.PageResponse;
import vn.rikkei.jobmatch.common.ResourceNotFoundException;
import vn.rikkei.jobmatch.application.ApplicationRepository;
import vn.rikkei.jobmatch.application.JobApplication;

@Service
@Transactional(readOnly = true)
public class JobService {

    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public JobService(JobRepository jobRepository, ApplicationRepository applicationRepository) {
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    public PageResponse<JobResponse> search(String level, String skill, int page, int size) {
        if (page < 0 || size < 1 || size > 50) {
            throw new BadRequestException("page phải >= 0, size từ 1 đến 50");
        }
        String lv = level == null || level.isBlank() ? null : level.trim().toUpperCase();
        String sk = skill == null || skill.isBlank() ? null : skill.trim();
        PageRequest p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "postedAt", "id"));
        return PageResponse.from(jobRepository.search(lv, sk, p).map(JobResponse::from));
    }

    public JobResponse getById(Long id) {
        return jobRepository.findById(id).map(JobResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin tuyển dụng id=" + id));
    }

    public JobStatsResponse stats() {
        Map<String, long[]> counts = new LinkedHashMap<>();
        for (String level : List.of("INTERN", "FRESHER", "JUNIOR", "MIDDLE")) {
            counts.put(level, new long[2]);
        }
        for (Job job : jobRepository.findAll()) {
            long[] count = counts.get(job.getLevel());
            if (count != null && "OPEN".equals(job.getStatus())) {
                count[0]++;
            }
        }
        for (JobApplication application : applicationRepository.findAll()) {
            long[] count = counts.get(application.getJob().getLevel());
            if (count != null) {
                count[1]++;
            }
        }
        List<JobStatsResponse.LevelStats> rows = counts.entrySet().stream()
                .map(entry -> new JobStatsResponse.LevelStats(entry.getKey(), entry.getValue()[0], entry.getValue()[1]))
                .toList();
        return new JobStatsResponse(rows);
    }
}
