<template>
  <div class="structure-grid">
    <div class="structure-col">
      <div class="structure-title">Model</div>
      <ul>
        <li>Student.java</li>
        <li>Teacher.java</li>
        <li>Course.java</li>
        <li>Clazz.java</li>
      </ul>
    </div>
    <div class="structure-col">
      <div class="structure-title">DAO</div>
      <ul>
        <li>StudentDbUtil.java</li>
        <li>TeacherDbUtil.java</li>
        <li>CourseDbUtil.java</li>
        <li>ClazzDbUtil.java</li>
      </ul>
    </div>
    <div class="structure-col">
      <div class="structure-title">Controller</div>
      <ul>
        <li>StudentControllerServlet</li>
        <li>TeacherControllerServlet</li>
        <li>CourseControllerServlet</li>
        <li>ClazzControllerServlet</li>
        <li>AuthControllerServlet</li>
      </ul>
    </div>
    <div class="structure-col">
      <div class="structure-title">Filter</div>
      <ul>
        <li>AuthFilter.java</li>
        <li>CharacterEncodingFilter</li>
      </ul>
    </div>
  </div>
</template>

<style scoped>
.structure-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 1rem;
}
.structure-col {
  background: #f8fafc;
  border-radius: 8px;
  padding: 0.75rem;
}
.structure-title {
  font-weight: 600;
  color: #3b82f6;
  margin-bottom: 0.5rem;
  font-size: 0.9em;
}
.structure-col ul {
  list-style: none;
  padding: 0;
  margin: 0;
  font-size: 0.75em;
}
.structure-col li {
  padding: 0.2rem 0;
  font-family: monospace;
}
</style>
