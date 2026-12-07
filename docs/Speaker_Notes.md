# AICLOPS - Speaker Notes

CENG 459 Cloud Technologies - Term Project Topic 8. Presentation: `docs/Presentation.pptx` (same notes are inside the slides).

| Part | Slides | Speaker |
|---|---|---|
| Introduction, idea, design, technologies | 1-5 | Mohammed Abdulrab |
| Demo, GitHub, local VM, AWS, testing | 6-10 | Khaled Baidan |
| Conclusion and questions | 11 | Mohammed Abdulrab |

Target time: about 1 minute per slide (10-12 minutes in total). Keep it simple and only describe what we really did.

## Slide 1 - Title and team

**Speaker:** Mohammed Abdulrab

Good morning. We are Mohammed Abdulrab and Khaled Baidan, and our CENG 459 project is AICLOPS, an AI-assisted application log analyzer. Our topic is Term Project Topic 8: write a simple Java program, put it on GitHub, clone it, run it in a local virtual machine, and then carry it to an AWS virtual machine. I will present the idea, the design and the technologies, and Khaled will show the demo, GitHub, the virtual machine and our test results.

## Slide 2 - Objective and required workflow

**Speaker:** Mohammed Abdulrab

The assignment is about the workflow, not about a big application. These are the six required steps. Steps one to four are done, and for each one we have a real screenshot. Steps five and six, the AWS part, were not performed, because an AWS account needs a payment card and we decided not to provide one. We prepared the AWS procedure, and Khaled will explain it. Our small extra is an optional AI explanation, which is switched off by default and is clearly separated from the normal output.

## Slide 3 - Application overview

**Speaker:** Mohammed Abdulrab

What does the program do? You give it a log file, or you paste log text and finish with a line END. It checks every line against sixteen simple rules, written as regular expressions. For each problem it prints the severity and category, the exact lines with their line numbers, a short explanation, and a few checks a person can do. On the right you see a real output from our virtual machine. The program never runs any command, it masks passwords and tokens, and it works offline.

## Slide 4 - Architecture

**Speaker:** Mohammed Abdulrab

This diagram has two parts. At the top is the deployment workflow: we write and test on the Windows laptop, push to GitHub, and clone from GitHub into the local Ubuntu VM. The AWS box is dashed because it was prepared but not deployed. At the bottom is the inside of the program: the input goes to the LogLoader, then to the LogAnalyzer with the rules, then to the ReportPrinter. The orange dashed path is the optional AI step, which only runs with the --ai option, a key, and the user's yes.

## Slide 5 - Technologies used

**Speaker:** Mohammed Abdulrab

We kept the technology list short on purpose. Java 21 with Maven for the program, JUnit 5 for 43 unit tests, Git and GitHub for version control, VirtualBox with Ubuntu Server 24.04 for the local VM, and OBS for the screen recording. The program has no runtime libraries; even the optional AI call uses Java's built-in HTTP client. AWS EC2 is shown in grey, because it was prepared but not used. Now Khaled will show the program running.

## Slide 6 - Java application demonstration

**Speaker:** Khaled Baidan

Here is the program running on our Windows laptop with the first sample log. The log has 22 lines; AICLOPS flags 12 of them in 9 categories, and the overall severity is CRITICAL because of an OutOfMemoryError and a fatal error. For each finding you see the line numbers, the explanation, and the suggested checks. For the demo there is also a small menu, run.cmd on Windows and run.sh on Linux. With the --ai option the program would show the masked lines and ask before sending anything; we did not make a real AI call in this project.

## Slide 7 - GitHub workflow

**Speaker:** Khaled Baidan

Before publishing we checked that no secrets go to GitHub: the .env file, keys and build output are ignored, and a search for key and token patterns only found the fake values in our tests. Then we created the public repository with the GitHub CLI and pushed. On the left is the repository opened in a signed-out browser window, so you can see it is public. On the right we cloned it into an empty folder and built it there: all 43 tests passed and Maven produced the runnable JAR.

## Slide 8 - Local VM deployment

**Speaker:** Khaled Baidan

For the local virtual machine we used VirtualBox 7.2 with the official Ubuntu Server 24.04 cloud image. A small cloud-init file creates our user and adds an SSH key. Inside the VM we installed Git, Java 21 and Maven with apt, cloned the project from GitHub, built it with all 43 tests passing, and ran it. The screenshot shows the VM console: the host name, Ubuntu version, Java version, the GitHub remote, and the analysis. Our biggest problem was here: with the Windows hypervisor on, the Ubuntu kernel froze during boot. Turning the hypervisor off for the project solved it.

## Slide 9 - AWS VM deployment (not performed)

**Speaker:** Khaled Baidan

The last two steps were to carry the program to an AWS virtual machine and run it there. We did not do this part. Creating and using an AWS account requires a payment card, and we decided not to provide one, so we created no AWS resources. We did not want to show anything we did not really do, so there are no AWS screenshots. What we prepared is the plan on the right. It uses exactly the same commands as the local VM, which is the point of the workflow: the program does not change between machines.

## Slide 10 - Testing and results

**Speaker:** Khaled Baidan

To test the program we wrote 43 JUnit tests. They cover the rules, the input reading, the secret masking, the command-line behaviour, and the AI request format, without any network calls. The same 43 tests passed in three places: our project folder on Windows, a fresh clone from GitHub, and the Ubuntu virtual machine. The table shows the real results for our three sample logs; the clean log correctly gives no findings. I will now give the word back to Mohammed for the conclusion.

## Slide 11 - Conclusion

**Speaker:** Mohammed Abdulrab

To conclude: we built a small Java program that gives a useful first reading of a log, works offline, and was carried through GitHub into a local virtual machine, with the same 43 tests passing everywhere. The AWS step was prepared but not performed because it needs a payment method. Our main lesson was that a problem can come from the host and not from the guest: reading the VirtualBox and kernel logs carefully is what found the cause, which is also the idea behind AICLOPS. Next steps would be the AWS deployment with an account, more rules, and testing the AI mode with a real provider. Thank you, we are happy to take your questions.

## Possible questions

- **Why is there no AWS screenshot?** We did not perform the AWS step: an AWS account needs a payment card and we chose not to provide one. We only show real evidence; the prepared procedure is in `docs/DEPLOYMENT.md`. *(Khaled)*
- **Is the analysis done by AI?** No. The main analysis is 16 rule-based checks that work offline. The AI mode is optional, off by default, and its output is labelled. We did not make a real AI call in this project. *(Mohammed)*
- **How do you protect secrets?** Passwords, tokens, keys and e-mails are masked on screen and before any AI request; `.env` and key files are git-ignored. *(Mohammed)*
- **Why did the VM not boot at first?** WSL2 keeps the Windows hypervisor on, so VirtualBox had to run through Hyper-V and the Ubuntu kernel got no timer interrupts. Turning the hypervisor off fixed it. *(Khaled)*
