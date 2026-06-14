package com.datalabel.config;

import com.datalabel.entity.AnnotationTemplate;
import com.datalabel.entity.User;
import com.datalabel.enums.AnnotationTypeEnum;
import com.datalabel.enums.DataTypeEnum;
import com.datalabel.enums.RoleEnum;
import com.datalabel.repository.AnnotationTemplateRepository;
import com.datalabel.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private AnnotationTemplateRepository annotationTemplateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initAnnotationTemplates();
        initTestUsers();
    }

    private void initTestUsers() {
        if (userRepository.count() > 0) {
            return;
        }

        User client = new User();
        client.setUsername("client");
        client.setPassword(passwordEncoder.encode("123456"));
        client.setRealName("张客户");
        client.setEmail("client@example.com");
        client.setPhone("13800000001");
        client.setRole(RoleEnum.CLIENT);
        client.setAvatar("");
        client.setCreditScore(100);
        client.setStatus(1);
        client.setTotalTaskCount(0);
        client.setAvgAccuracy(0.0);
        client.setCreateTime(LocalDateTime.now());
        client.setUpdateTime(LocalDateTime.now());
        userRepository.save(client);

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setRealName("李管理员");
        admin.setEmail("admin@example.com");
        admin.setPhone("13800000002");
        admin.setRole(RoleEnum.ADMIN);
        admin.setAvatar("");
        admin.setCreditScore(100);
        admin.setStatus(1);
        admin.setTotalTaskCount(0);
        admin.setAvgAccuracy(0.0);
        admin.setCreateTime(LocalDateTime.now());
        admin.setUpdateTime(LocalDateTime.now());
        userRepository.save(admin);

        User annotator1 = new User();
        annotator1.setUsername("annotator1");
        annotator1.setPassword(passwordEncoder.encode("123456"));
        annotator1.setRealName("王标注1");
        annotator1.setEmail("annotator1@example.com");
        annotator1.setPhone("13800000003");
        annotator1.setRole(RoleEnum.ANNOTATOR);
        annotator1.setAvatar("");
        annotator1.setCreditScore(98);
        annotator1.setStatus(1);
        annotator1.setSkills("IMAGE_CLASSIFICATION,IMAGE_BOUNDING_BOX,TEXT_CLASSIFICATION");
        annotator1.setExperienceLevel(2);
        annotator1.setTotalTaskCount(50);
        annotator1.setAvgAccuracy(0.95);
        annotator1.setCreateTime(LocalDateTime.now());
        annotator1.setUpdateTime(LocalDateTime.now());
        userRepository.save(annotator1);

        User annotator2 = new User();
        annotator2.setUsername("annotator2");
        annotator2.setPassword(passwordEncoder.encode("123456"));
        annotator2.setRealName("赵标注2");
        annotator2.setEmail("annotator2@example.com");
        annotator2.setPhone("13800000004");
        annotator2.setRole(RoleEnum.ANNOTATOR);
        annotator2.setAvatar("");
        annotator2.setCreditScore(95);
        annotator2.setStatus(1);
        annotator2.setSkills("IMAGE_SEGMENTATION,IMAGE_KEYPOINT,AUDIO_TRANSCRIPTION");
        annotator2.setExperienceLevel(3);
        annotator2.setTotalTaskCount(120);
        annotator2.setAvgAccuracy(0.97);
        annotator2.setCreateTime(LocalDateTime.now());
        annotator2.setUpdateTime(LocalDateTime.now());
        userRepository.save(annotator2);

        User auditor = new User();
        auditor.setUsername("auditor");
        auditor.setPassword(passwordEncoder.encode("123456"));
        auditor.setRealName("孙审核");
        auditor.setEmail("auditor@example.com");
        auditor.setPhone("13800000005");
        auditor.setRole(RoleEnum.AUDITOR);
        auditor.setAvatar("");
        auditor.setCreditScore(100);
        auditor.setStatus(1);
        auditor.setTotalTaskCount(0);
        auditor.setAvgAccuracy(0.0);
        auditor.setCreateTime(LocalDateTime.now());
        auditor.setUpdateTime(LocalDateTime.now());
        userRepository.save(auditor);
    }

    private void initAnnotationTemplates() throws Exception {
        if (annotationTemplateRepository.count() > 0) {
            return;
        }

        Map<String, Object> imageClassificationConfig = new HashMap<>();
        imageClassificationConfig.put("labels", new String[]{"cat", "dog", "bird", "fish", "other"});
        imageClassificationConfig.put("multiLabel", false);
        annotationTemplateRepository.save(createTemplate(
                "图片分类模板",
                DataTypeEnum.IMAGE,
                AnnotationTypeEnum.CLASSIFICATION,
                objectMapper.writeValueAsString(imageClassificationConfig),
                "标准图片分类标注模板，支持单标签分类"
        ));

        Map<String, Object> imageBoundingBoxConfig = new HashMap<>();
        imageBoundingBoxConfig.put("labels", new String[]{"person", "car", "bicycle", "truck", "traffic_light"});
        imageBoundingBoxConfig.put("allowOverlap", true);
        imageBoundingBoxConfig.put("minBoxSize", 10);
        annotationTemplateRepository.save(createTemplate(
                "目标检测模板",
                DataTypeEnum.IMAGE,
                AnnotationTypeEnum.BOUNDING_BOX,
                objectMapper.writeValueAsString(imageBoundingBoxConfig),
                "图片目标检测标注模板，支持多类别边界框标注"
        ));

        Map<String, Object> imageSegmentationConfig = new HashMap<>();
        imageSegmentationConfig.put("labels", new String[]{"background", "foreground", "object"});
        imageSegmentationConfig.put("toolTypes", new String[]{"brush", "polygon", "auto"});
        annotationTemplateRepository.save(createTemplate(
                "图像分割模板",
                DataTypeEnum.IMAGE,
                AnnotationTypeEnum.SEGMENTATION,
                objectMapper.writeValueAsString(imageSegmentationConfig),
                "像素级图像分割标注模板"
        ));

        Map<String, Object> imageKeypointConfig = new HashMap<>();
        imageKeypointConfig.put("keypoints", new String[]{
                "left_eye", "right_eye", "nose", "left_shoulder", "right_shoulder",
                "left_elbow", "right_elbow", "left_wrist", "right_wrist"
        });
        imageKeypointConfig.put("skeleton", new int[][]{{0, 2}, {1, 2}, {2, 3}, {2, 4}, {3, 5}, {4, 6}, {5, 7}, {6, 8}});
        annotationTemplateRepository.save(createTemplate(
                "人体关键点模板",
                DataTypeEnum.IMAGE,
                AnnotationTypeEnum.KEYPOINT,
                objectMapper.writeValueAsString(imageKeypointConfig),
                "人体姿态估计关键点标注模板"
        ));

        Map<String, Object> textClassificationConfig = new HashMap<>();
        textClassificationConfig.put("labels", new String[]{"positive", "negative", "neutral"});
        textClassificationConfig.put("multiLabel", false);
        annotationTemplateRepository.save(createTemplate(
                "文本情感分类模板",
                DataTypeEnum.TEXT,
                AnnotationTypeEnum.CLASSIFICATION,
                objectMapper.writeValueAsString(textClassificationConfig),
                "文本情感分析标注模板"
        ));

        Map<String, Object> textTranscriptionConfig = new HashMap<>();
        textTranscriptionConfig.put("language", "zh-CN");
        textTranscriptionConfig.put("maxLength", 5000);
        annotationTemplateRepository.save(createTemplate(
                "文本转写模板",
                DataTypeEnum.TEXT,
                AnnotationTypeEnum.TRANSCRIPTION,
                objectMapper.writeValueAsString(textTranscriptionConfig),
                "文本内容转写/校对模板"
        ));

        Map<String, Object> audioTranscriptionConfig = new HashMap<>();
        audioTranscriptionConfig.put("language", "zh-CN");
        audioTranscriptionConfig.put("speakerIdentification", false);
        audioTranscriptionConfig.put("maxDuration", 600);
        annotationTemplateRepository.save(createTemplate(
                "语音转写模板",
                DataTypeEnum.AUDIO,
                AnnotationTypeEnum.TRANSCRIPTION,
                objectMapper.writeValueAsString(audioTranscriptionConfig),
                "音频内容转写标注模板"
        ));

        Map<String, Object> audioClassificationConfig = new HashMap<>();
        audioClassificationConfig.put("labels", new String[]{"speech", "music", "noise", "silence"});
        audioClassificationConfig.put("multiLabel", false);
        annotationTemplateRepository.save(createTemplate(
                "音频分类模板",
                DataTypeEnum.AUDIO,
                AnnotationTypeEnum.CLASSIFICATION,
                objectMapper.writeValueAsString(audioClassificationConfig),
                "音频内容分类标注模板"
        ));

        Map<String, Object> videoClassificationConfig = new HashMap<>();
        videoClassificationConfig.put("labels", new String[]{"action", "scene", "object", "event"});
        videoClassificationConfig.put("frameInterval", 1);
        annotationTemplateRepository.save(createTemplate(
                "视频分类模板",
                DataTypeEnum.VIDEO,
                AnnotationTypeEnum.CLASSIFICATION,
                objectMapper.writeValueAsString(videoClassificationConfig),
                "视频内容分类标注模板"
        ));

        Map<String, Object> videoBoundingBoxConfig = new HashMap<>();
        videoBoundingBoxConfig.put("labels", new String[]{"person", "vehicle", "animal"});
        videoBoundingBoxConfig.put("tracking", true);
        annotationTemplateRepository.save(createTemplate(
                "视频目标跟踪模板",
                DataTypeEnum.VIDEO,
                AnnotationTypeEnum.BOUNDING_BOX,
                objectMapper.writeValueAsString(videoBoundingBoxConfig),
                "视频目标检测与跟踪标注模板"
        ));
    }

    private AnnotationTemplate createTemplate(String name, DataTypeEnum dataType,
                                              AnnotationTypeEnum annotationType,
                                              String config, String description) {
        AnnotationTemplate template = new AnnotationTemplate();
        template.setName(name);
        template.setDataType(dataType);
        template.setAnnotationType(annotationType);
        template.setConfig(config);
        template.setDescription(description);
        return template;
    }
}
