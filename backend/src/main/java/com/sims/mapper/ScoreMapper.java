package com.sims.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sims.dto.ScoreRankVO;
import com.sims.dto.ScoreVO;
import com.sims.dto.TotalRankVO;
import com.sims.entity.Score;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ScoreMapper extends BaseMapper<Score> {

    @Select("""
            <script>
            SELECT sc.id, sc.student_id AS studentId, sc.course_id AS courseId, sc.score, sc.exam_term AS examTerm,
                   s.student_no AS studentNo, s.name AS studentName, c.name AS courseName, c.code AS courseCode,
                   cl.name AS className, col.name AS collegeName
            FROM score sc
            JOIN student s ON sc.student_id = s.id
            JOIN course c ON sc.course_id = c.id
            LEFT JOIN class_info cl ON s.class_id = cl.id
            LEFT JOIN college col ON cl.college_id = col.id
            <where>
              <if test='courseId != null'>AND sc.course_id = #{courseId}</if>
              <if test='studentId != null'>AND sc.student_id = #{studentId}</if>
              <if test='examTerm != null and examTerm != ""'>AND sc.exam_term = #{examTerm}</if>
              <if test='academicYear != null and academicYear != ""'>AND sc.exam_term LIKE CONCAT(#{academicYear}, '%')</if>
              <if test='studentNo != null and studentNo != ""'>AND s.student_no LIKE CONCAT('%',#{studentNo},'%')</if>
              <if test='studentName != null and studentName != ""'>AND s.name LIKE CONCAT('%',#{studentName},'%')</if>
              <if test='collegeId != null'>AND cl.college_id = #{collegeId}</if>
              <if test='classId != null'>AND s.class_id = #{classId}</if>
            </where>
            ORDER BY s.student_no ASC, sc.exam_term ASC, c.code ASC
            </script>
            """)
    List<ScoreVO> selectScoreList(@Param("courseId") Long courseId,
                                  @Param("studentId") Long studentId,
                                  @Param("examTerm") String examTerm,
                                  @Param("studentNo") String studentNo,
                                  @Param("studentName") String studentName,
                                  @Param("academicYear") String academicYear,
                                  @Param("collegeId") Long collegeId,
                                  @Param("classId") Long classId);

    @Select("""
            <script>
            SELECT sc.id, sc.student_id AS studentId, sc.course_id AS courseId, sc.score, sc.exam_term AS examTerm,
                   s.student_no AS studentNo, s.name AS studentName, c.name AS courseName,
                   cl.name AS className, col.name AS collegeName,
                   <choose>
                     <when test='orderAsc != null and orderAsc == true'>
                       RANK() OVER (ORDER BY sc.score ASC) AS rankNo
                     </when>
                     <otherwise>
                       RANK() OVER (ORDER BY sc.score DESC) AS rankNo
                     </otherwise>
                   </choose>
            FROM score sc
            JOIN student s ON sc.student_id = s.id
            JOIN course c ON sc.course_id = c.id
            JOIN class_info cl ON s.class_id = cl.id
            JOIN college col ON cl.college_id = col.id
            <where>
              <if test='courseId != null'>AND sc.course_id = #{courseId}</if>
              <if test='examTerm != null and examTerm != ""'>AND sc.exam_term = #{examTerm}</if>
              <if test='collegeId != null'>AND cl.college_id = #{collegeId}</if>
              <if test='classId != null'>AND s.class_id = #{classId}</if>
            </where>
            <choose>
              <when test='orderAsc != null and orderAsc == true'>ORDER BY sc.score ASC, s.student_no ASC</when>
              <otherwise>ORDER BY sc.score DESC, s.student_no ASC</otherwise>
            </choose>
            </script>
            """)
    List<ScoreRankVO> rankByCourse(@Param("courseId") Long courseId,
                                   @Param("examTerm") String examTerm,
                                   @Param("collegeId") Long collegeId,
                                   @Param("classId") Long classId,
                                   @Param("orderAsc") Boolean orderAsc);

    @Select("""
            <script>
            SELECT s.id AS studentId, s.student_no AS studentNo, s.name AS studentName,
                   cl.name AS className, col.name AS collegeName,
                   d.name AS divisionName, d.code AS divisionCode, d.program_years AS programYears,
                   ROUND(SUM(sc.score),2) AS totalScore,
                   ROUND(AVG(sc.score),2) AS avgScore,
                   COUNT(sc.id) AS courseCount,
                   <choose>
                     <when test='sortBy != null and sortBy == "total"'>
                       <choose>
                         <when test='orderAsc != null and orderAsc == true'>
                           RANK() OVER (ORDER BY SUM(sc.score) ASC) AS rankNo
                         </when>
                         <otherwise>
                           RANK() OVER (ORDER BY SUM(sc.score) DESC) AS rankNo
                         </otherwise>
                       </choose>
                     </when>
                     <otherwise>
                       <choose>
                         <when test='orderAsc != null and orderAsc == true'>
                           RANK() OVER (ORDER BY AVG(sc.score) ASC) AS rankNo
                         </when>
                         <otherwise>
                           RANK() OVER (ORDER BY AVG(sc.score) DESC) AS rankNo
                         </otherwise>
                       </choose>
                     </otherwise>
                   </choose>
            FROM student s
            JOIN score sc ON sc.student_id = s.id
            JOIN class_info cl ON s.class_id = cl.id
            JOIN college col ON cl.college_id = col.id
            LEFT JOIN division d ON cl.division_id = d.id
            <where>
              <if test='examTerm != null and examTerm != ""'>AND sc.exam_term = #{examTerm}</if>
              <if test='classId != null'>AND s.class_id = #{classId}</if>
              <if test='collegeId != null'>AND cl.college_id = #{collegeId}</if>
              <if test='majorId != null'>AND cl.major_id = #{majorId}</if>
              <if test='divisionId != null'>AND cl.division_id = #{divisionId}</if>
              <if test='divisionCode != null and divisionCode != ""'>AND d.code = #{divisionCode}</if>
            </where>
            GROUP BY s.id
            <choose>
              <when test='sortBy != null and sortBy == "total"'>
                <choose>
                  <when test='orderAsc != null and orderAsc == true'>ORDER BY totalScore ASC, s.student_no ASC</when>
                  <otherwise>ORDER BY totalScore DESC, s.student_no ASC</otherwise>
                </choose>
              </when>
              <otherwise>
                <choose>
                  <when test='orderAsc != null and orderAsc == true'>ORDER BY avgScore ASC, s.student_no ASC</when>
                  <otherwise>ORDER BY avgScore DESC, s.student_no ASC</otherwise>
                </choose>
              </otherwise>
            </choose>
            </script>
            """)
    List<TotalRankVO> rankByTotal(@Param("examTerm") String examTerm,
                                  @Param("classId") Long classId,
                                  @Param("collegeId") Long collegeId,
                                  @Param("majorId") Long majorId,
                                  @Param("divisionId") Long divisionId,
                                  @Param("divisionCode") String divisionCode,
                                  @Param("sortBy") String sortBy,
                                  @Param("orderAsc") Boolean orderAsc);

    @Select("""
            SELECT t.levelName, COUNT(*) AS cnt FROM (
              SELECT CASE
                WHEN score >= 90 THEN '优秀'
                WHEN score >= 80 THEN '良好'
                WHEN score >= 70 THEN '中等'
                WHEN score >= 60 THEN '及格'
                ELSE '不及格'
              END AS levelName
              FROM score
            ) t
            GROUP BY t.levelName
            """)
    List<Map<String, Object>> scoreDistribution();
}
