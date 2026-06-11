import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface ProjectInfo {
  id: number
  name: string
}

export const useProjectStore = defineStore('project', () => {
  const currentProject = ref<ProjectInfo | null>(null)

  const setCurrentProject = (project: ProjectInfo | null) => {
    currentProject.value = project
  }

  return {
    currentProject,
    setCurrentProject
  }
})
