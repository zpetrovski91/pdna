
import { React, PropTypes, ComponentManager } from 'perun-core'
const { useEffect } = React
import useMount from '../../helpers/hooks/useMount'
import { categoriesToWatch, fieldsToDisable, subsectorsToWatch } from '../../components/Asset/config'

export default function SelectedAssetFormWrapper({ children, formid, formInstance }) {
  const categoryInput = document.getElementById('root_asset_type.basic_info_CATEGORY')
  const categoryToCompare = categoryInput?.value || ''

  useMount(() => {
    const formData = ComponentManager.getStateForComponent(formid, 'formTableData')
    const selectedCategory = formData?.['asset_type.basic_info']?.CATEGORY;
    if (ComponentManager.getStateForComponent(formid)) {
      const selectedSubsectorValue = ComponentManager.getStateForComponent(formid, 'selectedSubsectorValue');
      if (categoriesToWatch.includes(selectedCategory) && subsectorsToWatch.includes(selectedSubsectorValue)) {
        handleInput(true)
      }
    }
  })
  useEffect(() => {
    if (ComponentManager.getStateForComponent(formid)) {
      const selectedSubsectorValue = ComponentManager.getStateForComponent(formid, 'selectedSubsectorValue');
      if (categoriesToWatch.includes(categoryToCompare) && subsectorsToWatch.includes(selectedSubsectorValue)) {
        handleInput(true);
      } else if (subsectorsToWatch.includes(selectedSubsectorValue)) {
        handleInput(false);
      }
    }
  }, [categoryToCompare]);

  const handleInput = disable => {
    if (ComponentManager.getStateForComponent(formid)) {
      // Disable the needed input
      const uiSchema = ComponentManager.getStateForComponent(formid, 'uischema');
      if (uiSchema) {
        const value = { 'ui:disabled': disable }
        fieldsToDisable.forEach(({ section, key }) => {
          if (!uiSchema[section]) {
            uiSchema[section] = {};
          }
          uiSchema[section][key] = value;
        });

        ComponentManager.setStateForComponent(formid, 'uischema', uiSchema);
        formInstance.setState({ uischema: uiSchema });
      }

      // Set the value of the needed input to undefined
      const formData = ComponentManager.getStateForComponent(formid, 'formTableData');
      if (formData) {
        fieldsToDisable.forEach(({ section, key }) => {
          if (!formData[section]) {
            formData[section] = {};
          }
          formData[section][key] = disable ? undefined : (formData[section][key]);
        });

        ComponentManager.setStateForComponent(formid, 'formTableData', formData);
        formInstance.setState({ formTableData: formData });
      }
    }
  };

  return children
}

SelectedAssetFormWrapper.propTypes = {
  children: PropTypes.node,
  formid: PropTypes.string,
  formInstance: PropTypes.object
}