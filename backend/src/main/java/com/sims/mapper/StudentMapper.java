package com.sims.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sims.dto.StudentVO;
import com.sims.entity.Student;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface StudentMapper extends BaseMapper<Student> {

    @Select("""
            <script>
            SELECT s.id, s.user_id AS userId, s.class_id AS classId, s.student_no AS studentNo,
                   s.name, s.gender, s.grade, s.phone,
                   c.name AS className, c.college_id AS collegeId, col.name AS collegeName,
                   u.id AS universityId, u.name AS universityName, m.name AS majorName,
                   c.division_id AS divisionId, d.name AS divisionName, d.code AS divisionCode,
                   d.program_years AS programYears,
                   ROUND(IFNULL(AVG(sc.score),0),2) AS avgScore,
                   ROUND(IFNULL(SUM(sc.score),0),2) AS totalScore
            FROM student s
            LEFT JOIN class_info c ON s.class_id = c.id
            LEFT JOIN college col ON c.college_id = col.id
            LEFT JOIN university u ON col.university_id = u.id
            LEFT JOIN major m ON c.major_id = m.id
            LEFT JOIN division d ON c.division_id = d.id
            LEFT JOIN score sc ON sc.student_id = s.id
            <where>
              <if test='studentNo != null and studentNo != ""'>AND s.student_no LIKE CONCAT('%',#{studentNo},'%')</if>
              <if test='name != null and name != ""'>AND s.name LIKE CONCAT('%',#{name},'%')</if>
              <if test='gender != null and gender != ""'>AND s.gender = #{gender}</if>
              <if test='grade != null'>AND s.grade = #{grade}</if>
              <if test='classId != null'>AND s.class_id = #{classId}</if>
              <if test='collegeId != null'>AND c.college_id = #{collegeId}</if>
              <if test='universityId != null'>AND col.university_id = #{universityId}</if>
              <if test='majorId != null'>AND c.major_id = #{majorId}</if>
              <if test='divisionId != null'>AND c.division_id = #{divisionId}</if>
            </where>
            GROUP BY s.id
            ORDER BY s.id DESC
            </script>
            """)
    IPage<StudentVO> selectStudentPage(Page<StudentVO> page,
                                       @Param("studentNo") String studentNo,
                                       @Param("name") String name,
                                       @Param("gender") String gender,
                                       @Param("grade") Integer grade,
                                       @Param("classId") Long classId,
                                       @Param("collegeId") Long collegeId,
                                       @Param("universityId") Long universityId,
                                       @Param("majorId") Long majorId,
                                       @Param("divisionId") Long divisionId);
}
