import { React, Loading, axios, elements, connect } from 'perun-core'
const { Dropdown, alertUser } = elements
import { getInitialDependentDropdown, getNextDependentDropdown, isValidArray } from '../helpers/utils'

class AssetDependentDropdown extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      additionalFormData: {},
      existingFormData: undefined,
      subsectorDropdown: undefined,
      categoryDropdown: undefined,
      typeDropdown: undefined,
      additionalDropdown: undefined,
    }
  }

  componentDidMount() {
    const { formSchema, formData, sectionName } = this.props
    // Check if an existing record was selected
    if (formData.OBJECT_ID) {
      const existingFormData = {
        [sectionName]: {
          ...formData[sectionName]
        }
      }
      this.setState({ existingFormData }, () => {
        const initialDropdown = getInitialDependentDropdown(formSchema)
        this.getInitialCodelist(initialDropdown, true)
      })
    } else {
      const initialDropdown = getInitialDependentDropdown(formSchema)
      this.getInitialCodelist(initialDropdown)
    }
  }

  setFormData = (selectedValue, fieldName) => {
    const { sectionName, setParentState } = this.props
    const { additionalFormData, existingFormData } = this.state
    let formData = Object.assign({}, additionalFormData)
    if (existingFormData) {
      formData = Object.assign({}, existingFormData)
    }
    if (!formData[sectionName]) {
      formData[sectionName] = {}
    }
    formData[sectionName][fieldName] = selectedValue
    if (fieldName === 'CATEGORY') {
      formData[sectionName]['TYPE'] = undefined
      formData[sectionName]['ADDITIONAL'] = undefined
    } else if (fieldName === 'TYPE') {
      formData[sectionName]['ADDITIONAL'] = undefined
    }
    this.setState({ additionalFormData: formData }, () => {
      setParentState(additionalFormData)
    })
  }

  onChange = (e, fieldName) => {
    const { formSchema } = this.props
    const selectedValue = e.target.value
    this.setFormData(selectedValue, fieldName)

    switch (fieldName) {
      case 'CATEGORY':
        this.setState({ typeDropdown: undefined, additionalDropdown: undefined }, () => {
          const nextDropdown = getNextDependentDropdown(formSchema, fieldName)
          this.fetchCodelist(selectedValue, nextDropdown)
        })
        break;
      case 'TYPE':
        this.setState({ additionalDropdown: undefined }, () => {
          const nextDropdown = getNextDependentDropdown(formSchema, fieldName)
          this.fetchCodelist(selectedValue, nextDropdown)
        })
        break;
      default:
        break;
    }
  }

  generateExistingDropdown = (data, currentDropdown, selectedValue) => {
    const { sectionName, formConfig, formSchema } = this.props
    const { existingFormData } = this.state
    const elementId = `root_${sectionName}_${currentDropdown.fieldName}`
    // Default blank dropdown option
    let options = [{
      id: 'default',
      key: 'default',
      name: 'default',
      value: '',
      selected: true,
      disabled: true,
      hidden: true
    }]

    data.forEach(code => {
      let selected = false
      if (selectedValue && selectedValue === code['CODE_VALUE']) {
        selected = true
      }

      options.push({
        id: code['object_id'],
        key: code['object_id'],
        name: code['CODE_VALUE'],
        value: code['CODE_VALUE'],
        text: code['LBL_TRANSL'],
        selected,
      })
    })

    const labelText = formConfig.properties[sectionName].properties[currentDropdown.fieldName].title
    const requiredFieldsArr = formConfig.properties[sectionName].required
    let requiredAttr = false
    if (isValidArray(requiredFieldsArr, 1) && requiredFieldsArr.includes(currentDropdown.fieldName)) {
      requiredAttr = true
    }

    const nextDropdownElement = (
      <i
        id={`${elementId}_after`}
        key={`${elementId}_after`}
        className='icon-caret-right'
      />,
      <Dropdown
        id={elementId}
        key={`${elementId}_depddl`}
        className='form-control form-control-dependent-dropdown'
        style={{ display: 'inline-table', marginLeft: '8px' }}
        labelText={labelText}
        name={elementId}
        onChange={(e) => this.onChange(e, currentDropdown.fieldName)}
        options={options}
        required={requiredAttr}
      />
    )

    switch (currentDropdown.fieldName) {
      case 'CATEGORY':
        this.setState({ categoryDropdown: nextDropdownElement }, () => {
          const nextDropdown = getNextDependentDropdown(formSchema, currentDropdown.fieldName)
          this.fetchCodelist(selectedValue, nextDropdown, true)
        })
        break;
      case 'TYPE':
        this.setState({ typeDropdown: nextDropdownElement }, () => {
          if (existingFormData?.[sectionName]?.ADDITIONAL) {
            const nextDropdown = getNextDependentDropdown(formSchema, currentDropdown.fieldName)
            this.fetchCodelist(selectedValue, nextDropdown, true)
          }
        })
        break;
      case 'ADDITIONAL':
        this.setState({ additionalDropdown: nextDropdownElement })
        break;
      default:
        break;
    }
  }

  generateDropdown = (data, nextDropdown) => {
    const { sectionName, formConfig } = this.props
    const elementId = `root_${sectionName}_${nextDropdown.fieldName}`
    // Default blank dropdown option
    let options = [{
      id: 'default',
      key: 'default',
      name: 'default',
      value: '',
      selected: true,
      disabled: true,
      hidden: true
    }]

    data.forEach(code => {
      options.push({
        id: code['object_id'],
        key: code['object_id'],
        name: code['CODE_VALUE'],
        value: code['CODE_VALUE'],
        text: code['LBL_TRANSL'],
      })
    })

    const labelText = formConfig.properties[sectionName].properties[nextDropdown.fieldName].title
    const requiredFieldsArr = formConfig.properties[sectionName].required
    let requiredAttr = false
    if (isValidArray(requiredFieldsArr, 1) && requiredFieldsArr.includes(nextDropdown.fieldName)) {
      requiredAttr = true
    }

    const nextDropdownElement = (
      <i
        id={`${elementId}_after`}
        key={`${elementId}_after`}
        className='icon-caret-right'
      />,
      <Dropdown
        id={elementId}
        key={`${elementId}_depddl`}
        className='form-control form-control-dependent-dropdown'
        style={{ display: 'inline-table', marginLeft: '8px' }}
        labelText={labelText}
        name={elementId}
        onChange={(e) => this.onChange(e, nextDropdown.fieldName)}
        options={options}
        required={requiredAttr}
      />
    )

    switch (nextDropdown.fieldName) {
      case 'CATEGORY':
        this.setState({ categoryDropdown: nextDropdownElement })
        break;
      case 'TYPE':
        this.setState({ typeDropdown: nextDropdownElement })
        break;
      case 'ADDITIONAL':
        this.setState({ additionalDropdown: nextDropdownElement })
        break;
      default:
        break;
    }
  }

  fetchCodelist = (selectedValue, nextDropdown, isExisting) => {
    const { session, ddVerbPath, tableName, formData, sectionName } = this.props
    const codelistName = nextDropdown?.codelistName
    if (codelistName) {
      // Replace some of the params in the provided WS path
      let wsPath = ddVerbPath
      wsPath = wsPath.replace('%session', session)
      wsPath = wsPath.replace('%tableName', tableName)
      wsPath = wsPath.replace('%selectedVal', selectedValue)
      this.setState({ loading: true })
      axios.get(`${window.server}/${wsPath}`).then(res => {
        this.setState({ loading: false })
        if (res.data?.data?.items && isValidArray(res.data.data.items, 1)) {
          if (isExisting) {
            switch (nextDropdown.fieldName) {
              case 'CATEGORY': {
                const selectedCategory = formData[sectionName]?.CATEGORY
                this.generateExistingDropdown(res.data.data.items, nextDropdown, selectedCategory)
                break;
              }
              case 'TYPE': {
                const selectedType = formData[sectionName]?.TYPE
                this.generateExistingDropdown(res.data.data.items, nextDropdown, selectedType)
                break;
              }
              case 'ADDITIONAL': {
                const selectedAdditional = formData[sectionName]?.ADDITIONAL
                this.generateExistingDropdown(res.data.data.items, nextDropdown, selectedAdditional)
                break;
              }
              default:
                break;
            }
          } else {
            this.generateDropdown(res.data.data.items, nextDropdown)
          }
        }
      }).catch(err => {
        console.error(err)
        this.setState({ loading: false })
        const title = err.response?.data?.title || err
        const msg = err.response?.data?.message || ''
        alertUser(true, 'error', title, msg)
      })
    }
  }

  generateInitialDropdown = (data, initialDropdown, isExisting) => {
    const { elementId, formConfig, formSchema, formData, sectionName } = this.props
    const { existingFormData } = this.state
    const selectedValue = formData?.SUBSECTOR

    let options = []
    options.push({
      id: 'default',
      key: 'default',
      name: 'default',
      value: '',
      selected: true,
      disabled: true,
      hidden: true
    })

    // try to delete the original first item label
    try {
      const nodeList = document.querySelectorAll(`[for='${elementId}']`)
      nodeList[0].parentNode.removeChild(nodeList[0].parentNode.childNodes[0])
    } catch (error) {
      // could not find an element
      console.info(error)
    }

    const labelText = formConfig.properties[sectionName].properties['SUBSECTOR'].title
    const requiredFieldsArr = formConfig.properties[sectionName].required
    let requiredAttr = false
    if (isValidArray(requiredFieldsArr, 1) && requiredFieldsArr.includes('SUBSECTOR')) {
      requiredAttr = true
    }

    data.forEach(code => {
      let selected = false
      if (isExisting) {
        if (existingFormData?.[sectionName]?.SUBSECTOR === code['SVAROG_CODES.CODE_VALUE']) {
          selected = true
        }
      } else {
        if (selectedValue && selectedValue === code['SVAROG_CODES.CODE_VALUE']) {
          selected = true
        }
      }

      options.push({
        id: code['SVAROG_CODES.OBJECT_ID'],
        key: code['SVAROG_CODES.OBJECT_ID'],
        name: code['SVAROG_CODES.CODE_VALUE'],
        value: code['SVAROG_CODES.CODE_VALUE'],
        text: code['SVAROG_CODES.LABEL_CODE'],
        selected: selected
      })
    })

    const newElement = (
      <Dropdown
        id='SUBSECTOR_DEPENDENT_DROPDOWN'
        key='SUBSECTOR_DEPENDENT_DROPDOWN'
        labelText={labelText}
        style={{ display: 'inline-table' }}
        defaultValue='default'
        name='initialDropdown'
        options={options}
        required={requiredAttr}
        disabled
      />
    )

    this.setState({ initialDropdown: newElement }, () => {
      if (isExisting) {
        const nextDropdown = getNextDependentDropdown(formSchema, initialDropdown.fieldName)
        this.fetchCodelist(existingFormData?.[sectionName]?.SUBSECTOR, nextDropdown, isExisting)
      } else {
        this.setFormData(selectedValue, initialDropdown.fieldName)
        const nextDropdown = getNextDependentDropdown(formSchema, initialDropdown.fieldName)
        this.fetchCodelist(selectedValue, nextDropdown)
      }
    })
  }

  getInitialCodelist = (initialDropdown, isExisting) => {
    const { session } = this.props
    const codelistName = initialDropdown.codelistName
    if (codelistName) {
      this.setState({ loading: true })
      const url = `${window.server}/ReactElements/getTableWithFilter/${session}/SVAROG_CODES/PARENT_CODE_VALUE/${codelistName}/0`
      axios.get(url).then(res => {
        this.setState({ loading: false })
        if (res.data && isValidArray(res.data, 1)) {
          this.generateInitialDropdown(res.data, initialDropdown, isExisting)
        }
      }).catch(err => {
        console.error(err)
        this.setState({ loading: false })
        const title = err.response?.data?.title || err
        const msg = err.response?.data?.message || ''
        alertUser(true, 'error', title, msg)
      })
    }
  }

  render() {
    const { loading, initialDropdown, categoryDropdown, typeDropdown, additionalDropdown } = this.state

    return (
      <React.Fragment>
        {loading && <Loading />}
        {initialDropdown}
        {categoryDropdown}
        {typeDropdown}
        {additionalDropdown}
      </React.Fragment>
    )
  }
}

const mapStateToProps = (state) => ({
  session: state.security.svSession
})

export default connect(mapStateToProps)(AssetDependentDropdown)
