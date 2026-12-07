# AICLOPS — Deployment Guide

The same steps are used on every machine: install Git, Java 21 and Maven, clone the repository
from GitHub, build with Maven, run the JAR.

Repository: `https://github.com/engcryptoacademy-hue/AICLOPS`

---

## 1. Windows (development machine)

Requirements: JDK 21, Maven 3.9+, Git.

```powershell
git clone https://github.com/engcryptoacademy-hue/AICLOPS.git
cd AICLOPS
mvn clean package
java -jar target\aiclops.jar samples\app-errors.log
```

Or double-click `run.cmd` for a small test menu.

---

## 2. Local virtual machine (VirtualBox + Ubuntu Server 24.04)

### 2.1 Create the VM

We used the official **Ubuntu Server 24.04 LTS cloud image** (`ubuntu-24.04-server-cloudimg-amd64.ova`,
from `cloud-images.ubuntu.com`, SHA-256 checked) imported into VirtualBox:

| Setting | Value |
|---|---|
| Name | `AICLOPS-VM` |
| Memory / CPUs | 2048 MB / 2 vCPU |
| Disk | 20 GB (dynamic VDI) |
| Network | NAT, SSH port forward `127.0.0.1:2222 → 22` (reachable only from the host) |
| First-boot setup | cloud-init "NoCloud" seed ISO: creates user `student`, adds an SSH public key |

```powershell
VBoxManage import ubuntu-24.04-server-cloudimg-amd64.ova --vsys 0 --vmname AICLOPS-VM --basefolder E:\VMs --memory 2048 --cpus 2
VBoxManage modifyvm AICLOPS-VM --nic1 nat --natpf1 "ssh,tcp,127.0.0.1,2222,,22"
VBoxManage storageattach AICLOPS-VM --storagectl IDE --port 1 --device 0 --type dvddrive --medium seed.iso
VBoxManage startvm AICLOPS-VM --type gui
```

A normal Ubuntu Server ISO installation works the same way; only the first-boot setup differs.

> Note: on our Windows 10 host, Hyper-V/WSL2 was enabled, so VirtualBox could only run through the
> Windows hypervisor ("NEM" mode). In that mode the Ubuntu 24.04 kernel received no timer interrupts:
> it hung or panicked early in boot ("IO-APIC + timer doesn't work") with both VirtualBox 6.1.18 and
> 7.2.22. The fix was to turn the Windows hypervisor off for the project
> (`bcdedit /set hypervisorlaunchtype off` as administrator, then restart), so VirtualBox uses VT-x
> directly. Undo afterwards with `bcdedit /set hypervisorlaunchtype auto` and a restart.

### 2.2 Install the tools, clone, build and run (inside the VM)

```bash
sudo apt update
sudo apt install -y git openjdk-21-jdk-headless maven
git clone https://github.com/engcryptoacademy-hue/AICLOPS.git
cd AICLOPS
mvn clean package
java -jar target/aiclops.jar samples/app-errors.log
./run.sh          # optional test menu
```

---

## 3. AWS virtual machine (Amazon EC2)

> **Status in our project: not performed.** Creating or using an AWS account requires a payment
> method (credit/debit card), and we decided not to provide one. We did not use any paid service.
> The steps below are the procedure we prepared; they are the same commands we ran on the local
> Ubuntu VM, so the program is ready to run on EC2 when an account is available.

### 3.1 Before creating anything

- An EC2 instance, its disk (EBS) and a public IPv4 address can cost money. Check the current
  Free Tier / credit status of the account and the price of the instance type in the chosen region.
- Nothing is created without the team's explicit approval.

### 3.2 Instance settings

| Setting | Value |
|---|---|
| AMI | Ubuntu Server 24.04 LTS (Canonical, x86_64) |
| Instance type | smallest suitable type (e.g. `t3.micro`), free-tier status checked first |
| Storage | 8 GB gp3 |
| Key pair | our own public key imported (private key stays on the laptop, never in Git) |
| Security group | inbound **SSH (22) only from our own public IP (/32)**; nothing else open |

### 3.3 Connect, install, clone, build and run

```bash
ssh -i <private-key-file> ubuntu@<instance-public-ip>
sudo apt update
sudo apt install -y git openjdk-21-jdk-headless maven
git clone https://github.com/engcryptoacademy-hue/AICLOPS.git
cd AICLOPS
mvn clean package
java -jar target/aiclops.jar samples/app-errors.log
```

### 3.4 Clean up (avoid charges)

1. **Terminate** the instance (stopping it keeps the disk, which is still billed).
2. Check that its EBS volume was deleted (Delete-on-termination).
3. Delete the security group and the imported key pair.
4. Release any Elastic IP if one was allocated (we did not use one).

---

## 4. Optional AI mode on any machine

Not needed for the deployment. See README → "Optional AI mode". Keep the API key in a local `.env`
file or environment variable; never commit it.
