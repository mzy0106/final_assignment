package com.student.ui;

import com.student.model.Course;
import com.student.model.Student;
import com.student.model.User;
import com.student.model.Score;

import com.student.service.CourseService;
import com.student.service.StudentService;
import com.student.service.UserService;
import com.student.service.ScoreService;

import java.util.List;
import java.util.Scanner;

//接口 校验
interface InputValidator
{
    boolean isValid(String input);
}

public class ConsoleUI {
    private StudentService stuSer = new StudentService();
    private CourseService courseSer = new CourseService();
    private UserService userSer = new UserService();
    private ScoreService scoreSer = new ScoreService();
    Scanner sc = new Scanner(System.in);
    public void start()
    {
        System.out.println("===== 学生管理系统 =====");
        User currentUser = null;
        while(currentUser == null)
        {
            System.out.println("用户名: ");
            String username = sc.nextLine();
            System.out.println("密 码: ");
            String password = sc.nextLine();
            currentUser = userSer.login(username,password);
            if(currentUser == null)
            {
                System.out.println("用户名或密码错误,请重新输入!");
            }
        }
        System.out.println("\n登录成功! 角色: " + currentUser.getRole() + "\n");
        if("admin".equals(currentUser.getRole()))
        {
            adminMenu();
        }
        else if ("student".equals(currentUser.getRole()))
        {
            studentMenu(currentUser.getUsername());
        }
        else {
            System.out.println("无效角色!");
        }
    }

    //管理员菜单
    public void adminMenu()
    {
        while(true)
        {
            System.out.println("\n===== 管理员菜单 =====");
            System.out.println("1.添加学生");
            System.out.println("2.查看所有学生");
            System.out.println("3.按学号查询单个学生");
            System.out.println("4.修改学生信息");
            System.out.println("5.删除学生");
            System.out.println("6.课程管理");
            System.out.println("7.录入成绩");
            System.out.println("8.退出");
            System.out.print("请选择：");
            String choice = sc.nextLine();
            switch (choice) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    listStudents();
                    break;
                case "3":
                    queryStudent();
                    break;
                case "4":
                    updateStudent();
                    break;
                case "5":
                    deleteStudent();
                    break;
                case "6":
                    courseMenu();
                    break;
                case "7":
                    addScore();
                    break;
                case "8":
                    System.out.println("退出系统");
                    System.exit(0);
                default:
                    System.out.println("无效选项,请重新输入!");
                    break;
            }
        }
    }

    //学生菜单
    public void studentMenu(String studentId)
    {
        while(true)
        {
            System.out.println("\n===== 学生菜单 =====");
            System.out.println("1.查看我的信息");
            System.out.println("2.查看我的成绩");
            System.out.println("3.退出");
            System.out.print("请选择：");
            String choice = sc.nextLine();
            switch (choice)
            {
                case "1":
                    Student s = stuSer.getStudentById(studentId);
                    if(s!= null)
                    {
                        System.out.println("学号：" + s.getId());
                        System.out.println("姓名：" + s.getName());
                        System.out.println("性别：" + s.getGender());
                        System.out.println("班级：" + s.getCalssName());
                        System.out.println("--------------------------------------------------");
                    }
                    else
                    {
                        System.out.println("没有该学生！");
                    }
                    break;
                case "2":
                    viewMyScore(studentId);
                    break;
                case "3":
                    System.out.println("退出系统");
                    System.exit(0);
                default:
                    System.out.println("无效选项,请重新输入!");
                    break;
            }
        }
    }

    //课程管理子菜单
    private void courseMenu() {
        while(true)
        {
            System.out.println("\n===== 课程管理 =====");
            System.out.println("1. 添加课程");
            System.out.println("2. 查看所有课程");
            System.out.println("3. 按课程号查询");
            System.out.println("4. 修改课程");
            System.out.println("5. 删除课程");
            System.out.println("6. 返回上级菜单");
            System.out.print("请选择：");
            String choice = sc.nextLine();
            switch (choice){
                case "1": addCourse(); break;
                case "2": listCourses(); break;
                case "3": queryCourse(); break;
                case "4": updateCourse(); break;
                case "5": deleteCourse(); break;
                case "6": return;  // 退出这个方法，回到管理员主菜单
                default: System.out.println("无效选项");
            }
        }
    }

    //查看我的成绩
    private void viewMyScore(String studentId) {
        List<Score> scores = scoreSer.getAllScoreByStudentId(studentId);
        if (scores.isEmpty()) {
            System.out.println("你还没有任何成绩记录！");
            return;
        }

        System.out.println("\n你的成绩单：");
        System.out.printf("%-20s %-10s %-10s%n", "课程名", "成绩", "学期");
        System.out.println("------------------------------------------");

        for (Score s : scores) {
            System.out.printf("%-20s %-10.1f %-10s%n",
                    s.getCourseName(),
                    s.getScore(),
                    s.getSemester());
        }
    }


    //录入成绩
    public void addScore()
    {
        System.out.println("===== 录入成绩 =====");
        System.out.println("请输入学生学号：");
        String studentId = sc.nextLine();
        Student stu = stuSer.getStudentById(studentId);
        if(stu == null)
        {
            System.out.println("该学号不存在，请先添加学生！");
            return;
        }

        System.out.println("请输入课程号：");
        String courseId = sc.nextLine();
        Course c = courseSer.getCourseById(courseId);
        if(c == null)
        {
            System.out.println("该课程号不存在，请先添加课程！");
            return;
        }

        System.out.println("请输入成绩(0-100)：");
        String scoreStr = sc.nextLine();
        double score = 0;
        try{
            score = Double.parseDouble(scoreStr);
            if(score < 0 || score > 100)
            {
                System.out.println("成绩必须在0-100之间！");
                return;
            }
        }
        catch(NumberFormatException e)
        {
            System.out.println("成绩格式不正确！");
            return;
        }

        System.out.print("请输入学期（如2026春）：");
        String semester = sc.nextLine();
        if(semester.trim().isEmpty())
        {
            System.out.println("学期不能为空！");
            return;
        }

        Score s = new Score(studentId,courseId,score,semester);
        if(scoreSer.addScore(s))
        {
            System.out.println("成绩录入成功！");
        }
        else
        {
            System.out.println("录入失败，可能该学生该课程该学期已存在成绩！");
        }

    }

    //添加课程
    private void addCourse()
    {
        String id = promptUntilValid("课程号: ","课程号必须为3-12位字母或数字",
            input -> input != null && input.matches("^[a-zA-Z0-9]{3,12}$"));

        String name = promptUntilValid("课程名: ","课程名不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());

        String creditStr = promptUntilValid("学分: ","学分必须为1-5之间的数字（可含一位小数，如 3.5）",
                input -> input != null && input.matches("^([1-4](\\.\\d)?|5(\\.0)?)$"));
        double credit = Double.parseDouble(creditStr);

        String teacher = promptUntilValid("任课老师: ","任课老师不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());

        Course c = new Course(id,name,credit,teacher);
        if(courseSer.addCourse(c))
            System.out.println("添加成功! ");
            else
                System.out.println("添加失败，课程号可能重复！");
    }

    //按课程号删除课程
    private void deleteCourse()
    {
        System.out.println("请输入要删除的课程的课程号：");
        String id = sc.nextLine();
        if(courseSer.deleteCourse(id))
        {
            System.out.println("删除成功！");
        }
        else
        {
            System.out.println("删除失败，没有该课程！");
        }
    }

    //修改课程
    private void updateCourse()
    {
        String id = promptUntilValid("请输入要修改的课程的课程号：","课程号必须为3-12位字母或数字",
                input -> input != null && input.matches("^[a-zA-Z0-9]{3,12}$"));

        Course c = courseSer.getCourseById(id);
        if(c ==  null)
        {
            System.out.println("没有该课程！");
            return;
        }
        String name = promptUpdateField("新课程名(原:" + c.getName() + "): ","c.getName()","课程名不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());

        String creditStr = promptUpdateField("新学分(原:" + c.getCredit() + "): ","c.getcredit()","学分必须为1-5之间的数字（可含一位小数，如 3.5）",
                input -> input != null && input.matches("^([1-4](\\.\\d)?|5(\\.0)?)$"));
        double credit = Double.parseDouble(creditStr);

        String teacher = promptUpdateField("新任课老师(原:" + c.getTeacher() + "): ","c.getTeacher()","任课老师不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());

        c.setName(name);
        c.setCredit(credit);
        c.setTeacher(teacher);
        courseSer.updateCourse(c);
        System.out.println("修改成功！");
    }

    //按课程号查询课程
    private void queryCourse()
    {
        System.out.println("请输入要查询的课程的课程号：");
        String id = sc.nextLine();
        Course c = courseSer.getCourseById(id);
        if(c == null)
        {
            System.out.println("没有该课程！");
            return;
        }
        System.out.println("课程号：" + c.getId());
        System.out.println("课程名：" + c.getName());
        System.out.println("学分：" + c.getCredit());
        System.out.println("任课老师：" + c.getTeacher());
    }

    //列出所有课程
    private void listCourses()
    {
        List<Course> list = courseSer.getAllCourses();
        if(list.size() == 0)
        {
            System.out.println("没有课程！");
            return;
        }
        System.out.println("\n当前课程列表：");
        for(Course c : list)
        {
            System.out.println("课程号: " + c.getId() + "\t" + "课程名称: " +  c.getName() + "\t"
                    + "学分: " + c.getCredit() + "\t" + "教师：" + c.getTeacher());
        }
    }

    //添加学生
    private void addStudent()
    {
        String id = promptUntilValid("学号: ","学号必须为6-12位字母或数字",
                input -> input != null && input.matches("^[a-zA-Z0-9]{6,12}$"));

        String name = promptUntilValid("姓名: ","姓名不能空,长度2-20,不能含有数字",
                input -> input != null && input.trim().length() >= 2 && input.trim().length() <= 20
                && input.matches("^[^0-9]*$"));

        String gender = promptUntilValid("性别: ","性别只能为男或女",
                input -> input != null && input.equals("男") || input.equals("女") );

        String className = promptUntilValid("班级: ","班级不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());

        Student s = new Student(id,name,gender,className);
        if(stuSer.addStudent(s))
            System.out.println("添加成功! ");
        else
            System.out.println("添加失败,学号可能重复! ");
    }

    //所有学生信息
    private void listStudents()
    {
        System.out.println("所有学生信息：");
        for(Student s: stuSer.getAllStudents()) {
            System.out.println(s.getId() + "\t" + s.getName() + "\t" + s.getGender() + "\t" + s.getCalssName());
            System.out.println("--------------------------------------------------");
        }
    }

    //按学号查询
    private void queryStudent()
    {
        System.out.print("请输入要查询的学号：");
        String id = sc.nextLine();
        Student s = stuSer.getStudentById(id);
        if(s != null)
        {
            System.out.println("学号：" + s.getId());
            System.out.println("姓名：" + s.getName());
            System.out.println("性别：" + s.getGender());
            System.out.println("班级：" + s.getCalssName());
        }
        else
        {
            System.out.println("没有该学生！");
        }
    }

    //修改学生信息
    //修改时可以直接回车保留原信息
    private void updateStudent() {
        String id = promptUntilValid("请输入要修改信息的学号: ", "学号必须为6-12位字母或数字",
                input -> input != null && input.matches("^[a-zA-Z0-9]{6,12}$"));
        Student s = stuSer.getStudentById(id);
        if (s == null) {
            System.out.println("没有该学生！");
            return;
        }

        String name = promptUpdateField("新姓名: ", s.getName(), "姓名不能为空,长度2-20,不能含有数字",
                input -> input != null && input.trim().length() >= 2 && input.trim().length() <= 20 &&
                        input.matches("^[^0-9]*$"));

        String gender = promptUpdateField("新性别: ", s.getGender(), "性别只能为男或女",
                input -> input.matches("男|女"));

        String className = promptUpdateField("新班级: ", s.getCalssName(), "班级不能为空且不超过20字符",
                input -> input != null && input.length() <= 20 && !input.trim().isEmpty());
        s.setName(name);
        s.setGender(gender);
        s.setCalssName(className);
        stuSer.updateStudent(s);
        System.out.println("修改成功！");
    }

    //删除学生
    private void deleteStudent()
    {
        System.out.print("请输入要删除的学号：");
        String id = sc.nextLine();
        if(stuSer.deleteStudent(id))
        {
            System.out.println("删除成功！");
        }
        else
        {
            System.out.println("删除失败,未找到该学生!");
        }
    }
    //通用输入校验方法
    private String promptUntilValid(String prompt,String errorMsg,InputValidator validator)
    {
        while(true)
        {
            System.out.print(prompt);
            String input = sc.nextLine();
            if(validator.isValid(input))
            {
                return input;
            }
            System.out.println("错误:" + errorMsg);
        }
    }

    //通用修改字段校验方法
    private String promptUpdateField(String prompt,String oldValue,String errorMsg,InputValidator validator)
    {
        System.out.print(prompt + "(原: " + oldValue + "): ");
        String input = sc.nextLine();
        if(input.trim().isEmpty())
        {
            return oldValue;
        }

        while(!validator.isValid(input))
        {
           System.out.println("错误:" + errorMsg);
            System.out.print(prompt + "(原: " + oldValue + "): ");
            input = sc.nextLine();

            if(input.trim().isEmpty())
            {
                return oldValue;
            }
        }
        return input;
    }


}
