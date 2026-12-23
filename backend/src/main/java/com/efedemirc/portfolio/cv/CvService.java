package com.efedemirc.portfolio.cv;

import com.efedemirc.portfolio.education.EducationService;
import com.efedemirc.portfolio.experience.ExperienceService;
import com.efedemirc.portfolio.language.LanguageService;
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
    private final EducationService education;
    private final ProjectService projects;
    private final SkillService skills;
    private final LanguageService languages;
    private final CvRenderer renderer;

    private CvContent lastContent;
    private CvFile lastFile;

    CvService(ProfileService profile, ExperienceService experience, EducationService education,
            ProjectService projects, SkillService skills, LanguageService languages, CvRenderer renderer) {
        this.profile = profile;
        this.experience = experience;
        this.education = education;
        this.projects = projects;
        this.skills = skills;
        this.languages = languages;
        this.renderer = renderer;
    }

    CvFile getCv() {
        return getCv(new CvContent(profile.getProfile(), experience.getAll(), education.getAll(),
                projects.getAll(), skills.getAll(), languages.getAll()));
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
