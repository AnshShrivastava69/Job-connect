package com.jobconnect.config;

import com.jobconnect.job.JobListing;
import com.jobconnect.job.JobListingRepository;
import com.jobconnect.user.EmployerProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Fills an empty job board with sample jobs/internships so the app looks alive.
 * Runs only when there are no listings yet. Turn off with app.seed.sample-jobs=false.
 */
@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class SampleJobSeeder implements CommandLineRunner {

    private final JobListingRepository jobRepo;
    private final SystemEmployerProvider systemEmployerProvider;

    @Value("${app.seed.sample-jobs:true}")
    private boolean enabled;

    // title | skills | description
    private static final String[][] ROLES = {
        {"Java Backend Developer", "Java, Spring Boot, PostgreSQL, REST API", "Build and maintain REST services using Spring Boot and PostgreSQL. Write clean, tested code and work with a small agile team."},
        {"React Frontend Developer", "React, JavaScript, Tailwind CSS, HTML, CSS", "Create responsive user interfaces in React. Work closely with designers and backend engineers to ship features quickly."},
        {"Full Stack Developer", "React, Node.js, MongoDB, Express, JavaScript", "Own features end to end across a React frontend and a Node.js backend. Comfortable with databases and deployment."},
        {"Python Developer", "Python, Django, SQL, REST API, Git", "Develop backend services and automation scripts in Python. Write unit tests and review code with teammates."},
        {"Data Analyst", "SQL, Excel, Python, Power BI, Statistics", "Turn raw data into dashboards and insights. Work with product and business teams to answer questions with data."},
        {"Machine Learning Engineer", "Python, TensorFlow, Machine Learning, Pandas, SQL", "Train, evaluate and deploy machine learning models. Work with data pipelines and monitor model performance."},
        {"DevOps Engineer", "Docker, Kubernetes, AWS, CI/CD, Linux", "Automate builds and deployments, manage cloud infrastructure and keep services reliable."},
        {"Android Developer", "Kotlin, Android, Java, REST API, Git", "Build and improve our Android app. Focus on performance, clean architecture and great user experience."},
        {"UI/UX Designer", "Figma, UI Design, User Research, Prototyping", "Design intuitive web and mobile experiences. Run user research and turn findings into polished designs."},
        {"QA Automation Engineer", "Selenium, Java, TestNG, API Testing, SQL", "Create automated test suites, find bugs early and help the team release with confidence."},
        {"Cloud Engineer", "AWS, Terraform, Linux, Python, Networking", "Design and run secure, cost-efficient cloud infrastructure for production workloads."},
        {"Software Engineer", "Data Structures, Algorithms, Java, C++, OOP", "Solve interesting engineering problems, write maintainable code and grow with mentorship from senior engineers."},
    };
    private static final String[] COMPANIES = {"TechNova Solutions", "CloudNest", "Infosys", "Zenith Labs", "PixelCraft Studio", "DataBridge Analytics", "Finverse", "BrightPath Systems", "CodeCrafters", "Nimbus Technologies"};
    private static final String[] LOCATIONS = {"Bengaluru", "Hyderabad", "Pune", "Mumbai", "Delhi NCR", "Chennai", "Remote", "Indore", "Noida", "Gurugram"};
    private static final String[] SALARY = {"₹4-6 LPA", "₹6-9 LPA", "₹8-12 LPA", "₹10-15 LPA", "₹5-8 LPA", "₹12-18 LPA"};
    private static final String[] EXPERIENCE = {"Freshers OK", "0-2 years", "1-3 years", "2-5 years"};

    @Override
    public void run(String... args) {
        if (!enabled) return;
        jobRepo.deleteBySourceIsNotNull(); // remove any jobs imported earlier from outside sites
        if (jobRepo.count() > 0) return;

        EmployerProfile employer = systemEmployerProvider.get();
        int n = 0;
        // 24 jobs + 8 internships
        for (int i = 0; i < 32; i++) {
            String[] role = ROLES[i % ROLES.length];
            boolean intern = i % 4 == 3;
            jobRepo.save(JobListing.builder()
                    .title(intern ? role[0] + " Intern" : role[0])
                    .description(role[2] + "\n\nWhat we offer: flexible hours, mentorship, learning budget and a friendly team."
                            + "\n\nHow to apply: submit your application with your resume through JobConnect.")
                    .type(intern ? JobListing.ListingType.INTERNSHIP : JobListing.ListingType.JOB)
                    .location(LOCATIONS[(i * 3) % LOCATIONS.length])
                    .salaryRange(intern ? "₹" + (10 + (i % 4) * 5) + ",000/month" : SALARY[i % SALARY.length])
                    .skillsRequired(role[1])
                    .experienceRequired(intern ? "Students / Freshers" : EXPERIENCE[i % EXPERIENCE.length])
                    .deadline(LocalDate.now().plusDays(15 + (i * 5) % 60))
                    .externalCompany(COMPANIES[(i * 7) % COMPANIES.length])
                    .employer(employer)
                    .status(JobListing.ListingStatus.OPEN)
                    .build());
            n++;
        }
        log.info("Seeded {} sample job listings", n);
    }

}
