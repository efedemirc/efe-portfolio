package com.efedemirc.portfolio.cv;

import com.efedemirc.portfolio.experience.ExperienceService;
import com.efedemirc.portfolio.profile.ProfileService;
import com.efedemirc.portfolio.project.ProjectService;
import com.efedemirc.portfolio.skill.SkillService;
import java.text.Normalizer;
import org.springframework.stereotype.Service;

/** Creates the CV from the current content and keeps the last one, because rendering is slow compared to reading. */
@Service
public class CvService {

    private final ProfileService profile;
    private final ExperienceService experience;
    private final ProjectService projects;
    private final SkillService skills;
    private final CvRenderer renderer;

    private CvContent lastContent;
    private CvFile lastFile;

    CvService(ProfileService profile, ExperienceService experience, ProjectService projects, SkillService skills,
            CvRenderer renderer) {
        this.profile = profile;
        this.experience = experience;
        this.projects = projects;
        this.skills = skills;
        this.renderer = renderer;
    }

    CvFile getCv() {
        return getCv(new CvContent(profile.getProfile(), experience.getAll(), projects.getAll(), skills.getAll()));
    }

    /** Synchronized, so many downloads at the same time still render the file only once. */
    synchronized CvFile getCv(CvContent content) {
        if (!content.equals(lastContent)) {
            lastFile = new CvFile(fileName(content.profile().fullName()), renderer.render(content));
            lastContent = content;
        }
        return lastFile;
    }

    /** Plain letters only, because not every browser and mail program handles others in file names. */
    static String fileName(String fullName) {
        String plain = Normalizer.normalize(fullName.replace('ı', 'i'), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return plain.replaceAll("[^A-Za-z0-9]+", "_") + "_CV.pdf";
    }
}
