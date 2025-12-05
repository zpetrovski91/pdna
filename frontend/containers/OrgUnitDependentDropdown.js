import { React, Loading, axios, elements, connect } from 'perun-core'
const { Dropdown, alertUser } = elements
import { getInitialDependentDropdown, getNextDependentDropdown, isValidArray } from '../helpers/utils'

class OrgUnitDependentDropdown extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      loading: false,
      jsonSchema: undefined,
      uiSchema: undefined,
      initialDropdown: undefined,
      level2Dropdown: undefined,
      level3Dropdown: undefined,
      level4Dropdown: undefined,
      level5Dropdown: undefined,
    }
  }

  componentDidMount() {
    this.getFormSchemas()
  }

  getFormSchemas = () => {
    const { session } = this.props
    const schemaUrls = [
      {
        path: `${window.server}/ReactElements/getTableJSONSchema/${session}/LOCATION`,
        type: 'jsonSchema',
      },
      {
        path: `${window.server}/ReactElements/getTableUISchema/${session}/LOCATION`,
        type: 'uiSchema',
      },
    ]

    this.setState({ loading: true })
    const promises = schemaUrls.map(async urlObj => {
      const { path, type } = urlObj
      return await axios.get(path).then(response => ({ response, type })).catch(err => console.error(err))
    })

    Promise.all(promises).then(promise => {
      promise.forEach(result => {
        this.setState({ [result.type]: result.response.data })
      })
    }).catch(err => {
      console.error(err)
    }).finally(() => {
      this.setState({ loading: false }, () => {
        const { uiSchema } = this.state
        const initialDropdown = getInitialDependentDropdown(uiSchema)
        this.getInitialCodelist(initialDropdown)
      })
    })
  }

  onChange = (e, fieldName) => {
    const { setSelectedLocationFromDepDropdown } = this.props
    const { uiSchema } = this.state
    const selectedValue = e.target.value
    let selectedName = ''
    const selectedOptions = Array.from(e.target.selectedOptions)
    selectedOptions.forEach(option => {
      selectedName = option.innerText
    })

    if (setSelectedLocationFromDepDropdown instanceof Function) {
      setSelectedLocationFromDepDropdown({ value: selectedValue, name: selectedName })
    }

    switch (fieldName) {
      case 'LEVEL_2':
        this.setState({ level3Dropdown: undefined, level4Dropdown: undefined, level5Dropdown: undefined }, () => {
          const nextDropdown = getNextDependentDropdown(uiSchema, fieldName)
          this.fetchCodelist(selectedValue, nextDropdown)
        })
        break;
      case 'LEVEL_3':
        this.setState({ level4Dropdown: undefined, level5Dropdown: undefined }, () => {
          const nextDropdown = getNextDependentDropdown(uiSchema, fieldName)
          this.fetchCodelist(selectedValue, nextDropdown)
        })
        break;
      case 'LEVEL_4':
        this.setState({ level5Dropdown: undefined }, () => {
          const nextDropdown = getNextDependentDropdown(uiSchema, fieldName)
          this.fetchCodelist(selectedValue, nextDropdown)
        })
        break;
      case 'LEVEL_5': {
        const nextDropdown = getNextDependentDropdown(uiSchema, fieldName)
        this.fetchCodelist(selectedValue, nextDropdown)
        break;
      }
      default:
        break;
    }
  }

  generateDropdown = (data, nextDropdown) => {
    const { jsonSchema } = this.state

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

    const labelText = jsonSchema.properties['location.info'].properties[nextDropdown.fieldName].title
    const elementId = `${nextDropdown.fieldName}_DEPENDENT_DROPDOWN`

    const nextDropdownElement = (
      <Dropdown
        id={elementId}
        key={elementId}
        className='form-control form-control-dependent-dropdown'
        style={{ display: 'inline-table', marginLeft: '8px' }}
        labelText={labelText}
        name={elementId}
        onChange={(e) => this.onChange(e, nextDropdown.fieldName)}
        options={options}
      />
    )

    switch (nextDropdown.fieldName) {
      case 'LEVEL_2':
        this.setState({ level2Dropdown: nextDropdownElement })
        break;
      case 'LEVEL_3':
        this.setState({ level3Dropdown: nextDropdownElement })
        break;
      case 'LEVEL_4':
        this.setState({ level4Dropdown: nextDropdownElement })
        break;
      case 'LEVEL_5':
        this.setState({ level5Dropdown: nextDropdownElement })
        break;
      default:
        break;
    }
  }

  fetchCodelist = (selectedValue, nextDropdown) => {
    const { session, setSelectedLocationObjIdFromDepDropdown, isFromAdmConsole } = this.props
    const codelistName = nextDropdown?.codelistName
    if (codelistName) {
      this.setState({ loading: true })
      let url = `${window.server}/WsPdna/getDependentDropdownOrgUnits/${session}/${selectedValue}`
      if (isFromAdmConsole) {
        url = `${window.server}/WsPdna/getDependentDropdown/${session}/LOCATION/${selectedValue}`
      }
      axios.get(url).then(res => {
        this.setState({ loading: false })

        if (setSelectedLocationObjIdFromDepDropdown instanceof Function) {
          setSelectedLocationObjIdFromDepDropdown(res?.data?.data?.LOCATION_OBJ_ID)
        }

        if (res.data?.data?.items && isValidArray(res.data.data.items, 1)) {
          this.generateDropdown(res.data.data.items, nextDropdown)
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

  generateInitialDropdown = (data, initialDropdown) => {
    const { rootLocation } = this.props
    const { jsonSchema, uiSchema } = this.state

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

    const labelText = jsonSchema.properties['location.info'].properties[initialDropdown.fieldName].title

    data.forEach(code => {
      let selected = false
      if (rootLocation?.value === code['SVAROG_CODES.CODE_VALUE']) {
        selected = true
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
        id='LOCATION_DEPENDENT_DROPDOWN'
        key='LOCATION_DEPENDENT_DROPDOWN'
        labelText={labelText}
        style={{ display: 'inline-table' }}
        defaultValue='default'
        name='initialDropdown'
        options={options}
        disabled
      />
    )

    this.setState({ initialDropdown: newElement }, () => {
      const nextDropdown = getNextDependentDropdown(uiSchema, initialDropdown.fieldName)
      this.fetchCodelist(rootLocation?.value, nextDropdown)
    })
  }

  getInitialCodelist = (initialDropdown) => {
    const { session } = this.props
    const codelistName = initialDropdown.codelistName
    if (codelistName) {
      this.setState({ loading: true })
      const url = `${window.server}/ReactElements/getTableWithFilter/${session}/SVAROG_CODES/PARENT_CODE_VALUE/${codelistName}/0`
      axios.get(url).then(res => {
        this.setState({ loading: false })
        if (res.data && isValidArray(res.data, 1)) {
          this.generateInitialDropdown(res.data, initialDropdown)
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
    const { loading, initialDropdown, level2Dropdown, level3Dropdown, level4Dropdown, level5Dropdown } = this.state

    return (
      <React.Fragment>
        {loading && <Loading />}
        {initialDropdown}
        {level2Dropdown}
        {level3Dropdown}
        {level4Dropdown}
        {level5Dropdown}
      </React.Fragment>
    )
  }
}

const mapStateToProps = (state) => ({
  session: state.security.svSession,
  rootLocation: state.rootLocation.location,
})

export default connect(mapStateToProps)(OrgUnitDependentDropdown)
