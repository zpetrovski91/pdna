import { React, PropTypes, ComponentManager, redux } from 'perun-core';
const { useEffect } = React;
const { store } = redux;
import { categoriesToWatch, fieldsToDisable, subsectorsToWatch } from '../../components/Asset/config';

export default function MainAssetFormWrapper({ children, formid, formInstance }) {
  const formData = store.getState()?.[formid]?.formTableData;
  const category = formData?.['asset_type.basic_info']?.CATEGORY;

  useEffect(() => {
    if (ComponentManager.getStateForComponent(formid)) {
      const selectedSubsectorValue = ComponentManager.getStateForComponent(formid, 'selectedSubsectorValue');
      if (categoriesToWatch.includes(category) && subsectorsToWatch.includes(selectedSubsectorValue)) {
        handleInput(true);
      } else if (subsectorsToWatch.includes(selectedSubsectorValue)) {
        handleInput(false);
      }
    }
  }, [category]);

  const handleInput = disable => {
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
        formData[section][key] = disable ? undefined : (formData[section][key] || '');
      });
      ComponentManager.setStateForComponent(formid, 'formTableData', formData);
      formInstance.setState({ formTableData: formData });
    }
  };

  return children;
}

MainAssetFormWrapper.propTypes = {
  children: PropTypes.node,
  formid: PropTypes.string.isRequired,
  formInstance: PropTypes.object.isRequired,
};