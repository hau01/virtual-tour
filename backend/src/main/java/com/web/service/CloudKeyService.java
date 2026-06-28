package com.web.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.web.entity.CloudKey;
import com.web.exception.MessageException;
import com.web.repository.CloudKeyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CloudKeyService {

    @Autowired
    private CloudKeyRepository cloudKeyRepository;

    public List<CloudKey> findAllList() throws Exception {
        List<CloudKey> list = cloudKeyRepository.findAll();
        for(CloudKey c : list){
            c.setUsed(getInfor(c));
        }
        return list;
    }

    public CloudKey saveOrUpdate(CloudKey cloudKey){
        if(cloudKey.getId() == null){
            cloudKey.setCreatedDate(LocalDateTime.now());
        }
        else{
            CloudKey c = cloudKeyRepository.findById(cloudKey.getId()).get();
            cloudKey.setCreatedDate(c.getCreatedDate());
        }
        if(cloudKey.getIsPrimary() == true){
            cloudKeyRepository.setFalse();
        }
        cloudKeyRepository.save(cloudKey);
        return cloudKey;
    }

    public void delete(Long id){
        CloudKey cloudKey = cloudKeyRepository.findById(id).get();
        if(cloudKey.getIsPrimary() == true){
            throw new MessageException("Không được xóa key chính");
        }
        cloudKeyRepository.deleteById(id);
    }

    public CloudKey findById(Long id) {
        return cloudKeyRepository.findById(id).get();
    }

    public String getInfor(CloudKey cloudKey) throws Exception {
        Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudKey.getCloudName(),
                "api_key", cloudKey.getApiKey(),
                "api_secret", cloudKey.getApiSecret()
        ));
        Map result = cloudinary.api().usage(ObjectUtils.emptyMap());

        Map storage = (Map) result.get("storage");

        Long usage = ((Number) storage.get("usage")).longValue();

        long total = 1024L * 1024L * 1024L; // 1 GB
        long remaining = total - usage;

        double percent = usage * 100.0 / total;

        String used = String.format("%.2f MB", usage / 1024.0 / 1024.0);
        String remain = String.format("%.2f MB", remaining / 1024.0 / 1024.0);
        String percentText = String.format("%.2f%%", percent);

        String warning;
        if (percent >= 90) {
            warning = "<span style='color:red;font-weight:bold'>⚠ Dung lượng gần đầy! Hãy xóa ảnh không dùng hoặc nâng cấp gói Cloudinary.</span>";
        } else if (percent >= 70) {
            warning = "<span style='color:orange;font-weight:bold'>⚠ Dung lượng đã sử dụng trên 70%, nên theo dõi thường xuyên.</span>";
        } else {
            warning = "<span style='color:green;font-weight:bold'>✔ Dung lượng còn đủ để sử dụng.</span>";
        }

        String s =
                "<b>Đã dùng:</b> " + used +
                        "<br><b>Còn lại:</b> " + remain +
                        "<br><b>Tổng:</b> 1 GB" +
                        "<br><b>Đã sử dụng:</b> " + percentText +
                        "<br><br>" + warning;

        return s;
    }
}
