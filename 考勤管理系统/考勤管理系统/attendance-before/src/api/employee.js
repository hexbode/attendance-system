import request from '../utils/request'


export const listEmployee = (data) => {
    return request.get('/employee/list',{params:data})
}

export const addEmployee = (data) => {
    return request.post('/employee/add', data)
}

export const updateEmployee = (data) => {
    return request.put('/employee/edit', data)
}

export const removeEmployee = (id) => {
    return request.delete('/employee/remove/'+id)
}

export const getEmployeeById = (id) => {
    return request.get(`/employee/${id}`)
}
  