import { React, PropTypes, ComponentManager } from 'perun-core'
const { useEffect } = React

const RegisterUserFormWrapper = ({ children, formid, formInstance }) => {
  useEffect(() => {
    let formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    if (formData) {
      formData.USER_TYPE = 'INTERNAL'
      ComponentManager.setStateForComponent(formid, 'formTableData', formData)
      formInstance.setState({ formTableData: formData })
    }
  }, [formid, formInstance])

  return children
}

RegisterUserFormWrapper.propTypes = {
  children: PropTypes.node,
  formid: PropTypes.string,
  formInstance: PropTypes.object
}

export default RegisterUserFormWrapper
