def factorList = execution.getVariable("factorList");
def govTechResponse = execution.getVariable("govTechResponse");
def requestInfo = execution.getVariable("requestInfo");
def parentProcessDefinitionKey = execution.getVariable("parentProcessDefinitionKey");
def factorTitle = "К сожалению, сейчас мы не можем Вам выдать кредит";
def factorDesc = "Вы не подходите по одному из условий кредитования";
def vars = execution.getVariable("vars");

if (parentProcessDefinitionKey == "payment_grnts_online") {
    factorTitle = vars.FLOW.wiremock.textSFTitle;
    factorDesc = vars.FLOW.wiremock.textSFDesc;
}

// Handle case where govTechResponse is directly an array
def responseData = govTechResponse;

// If govTechResponse has a data property, use it
if (govTechResponse != null && govTechResponse.data != null) {
    responseData = govTechResponse.data;
}

if (responseData != null && responseData.size() > 0) {
    for (def item : responseData) {
        // Check if taxpayerDataList exists and is not empty
        if (item.taxpayerDataList != null && item.taxpayerDataList.size() > 0) {
            // Get the first taxpayerData entry
            def taxpayerData = item.taxpayerDataList[0];
            
            // Check if actType is not null and not empty
            if (taxpayerData.actType != null && taxpayerData.actType.trim() != "") {
                def factor = [
                    title   : factorTitle,
                    descr   : factorDesc,
                    code    : taxpayerData.actType,  // Use actType value as code (e.g., "INACTIVE")
                    priority: 1,
                    comment : ""
                ];
                factorList.add(factor);
                execution.setVariable("factorList", factorList);
                return;  // Exit after adding factor
            }
        }
    }
}
