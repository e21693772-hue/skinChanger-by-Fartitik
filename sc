
--[[
    ALL GAMES HUB V1
    Visual-only customization
    Local accessory loader - no Humanoid:ApplyDescription()
    RightShift - Show / Hide
]]

-- SERVICES
local Players = game:GetService("Players")
local UIS = game:GetService("UserInputService")
local HttpService = game:GetService("HttpService")
local TweenService = game:GetService("TweenService")

local Player = Players.LocalPlayer

-- ENVIRONMENT
local ENV = (getgenv and getgenv()) or _G

-- FILE SYSTEM
local ROOT = "ALL GAMES HUB"
local CONFIG_DIR = ROOT .. "/Configs"
local SETTINGS_DIR = ROOT .. "/Settings"

local function fs(name, ...)
    local fn = ENV[name] or _G[name]
    if type(fn) == "function" then
        local ok, result = pcall(fn, ...)
        if ok then return result end
    end
end

local function setupFolders()
    if not fs("isfolder", ROOT) then
        fs("makefolder", ROOT)
    end
    if not fs("isfolder", CONFIG_DIR) then
        fs("makefolder", CONFIG_DIR)
    end
    if not fs("isfolder", SETTINGS_DIR) then
        fs("makefolder", SETTINGS_DIR)
    end
end

setupFolders()

-- STATE
local state = {
    shirtId = "",
    pantsId = "",
    preset = "Default",

    hatIds = "",
    hairIds = "",
    faceAccessoryIds = "",
    neckAccessoryIds = "",
    shoulderAccessoryIds = "",
    frontAccessoryIds = "",
    backAccessoryIds = "",
    waistAccessoryIds = "",

    language = "EN"
}

local accessoryFields = {
    {"Hats", "hatIds", "HatAccessory"},
    {"Hair", "hairIds", "HairAccessory"},
    {"Face", "faceAccessoryIds", "FaceAccessory"},
    {"Neck", "neckAccessoryIds", "NeckAccessory"},
    {"Shoulder", "shoulderAccessoryIds", "ShoulderAccessory"},
    {"Front", "frontAccessoryIds", "FrontAccessory"},
    {"Back", "backAccessoryIds", "BackAccessory"},
    {"Waist", "waistAccessoryIds", "WaistAccessory"}
}

-- THEME
local C = {
    Background = Color3.fromRGB(13, 16, 23),
    Panel = Color3.fromRGB(20, 25, 34),
    Panel2 = Color3.fromRGB(27, 34, 45),
    Cyan = Color3.fromRGB(0, 210, 230),
    Text = Color3.fromRGB(235, 242, 250),
    Muted = Color3.fromRGB(135, 150, 165),
    Red = Color3.fromRGB(220, 75, 85)
}

-- TRANSLATIONS
local translations = {
    EN = {
        skin = "Skin Changer",
        configs = "Configs",
        settings = "Settings",
        preset = "PRESETS",
        default = "Default",
        dark = "Dark",
        neon = "Neon",
        clothing = "CLASSIC CLOTHING",
        shirt = "Shirt ID",
        pants = "Pants ID",
        accessories = "3D ACCESSORIES",
        hats = "Hats",
        hair = "Hair",
        face = "Face accessories",
        neck = "Neck",
        shoulder = "Shoulder",
        front = "Front",
        back = "Back",
        waist = "Waist",
        apply = "APPLY APPEARANCE",
        configName = "Config name",
        save = "Save",
        load = "Load",
        delete = "Delete",
        refresh = "Refresh list",
        language = "Language",
        langButton = "Switch to RU",
        info = "Local visual changes only. Some games block client-side accessories.",
        saved = "Config saved",
        loaded = "Config loaded",
        deleted = "Config deleted",
        error = "Operation failed",
        noCharacter = "Character not found",
        applied = "Appearance updated"
    },
    RU = {
        skin = "Смена внешности",
        configs = "Конфиги",
        settings = "Настройки",
        preset = "ПРЕСЕТЫ",
        default = "Обычный",
        dark = "Тёмный",
        neon = "Неон",
        clothing = "КЛАССИЧЕСКАЯ ОДЕЖДА",
        shirt = "ID рубашки",
        pants = "ID штанов",
        accessories = "3D АКСЕССУАРЫ",
        hats = "Шляпы",
        hair = "Волосы",
        face = "Аксессуары лица",
        neck = "Шея",
        shoulder = "Плечи",
        front = "Перед",
        back = "Спина",
        waist = "Пояс",
        apply = "ПРИМЕНИТЬ ВНЕШНОСТЬ",
        configName = "Название конфига",
        save = "Сохранить",
        load = "Загрузить",
        delete = "Удалить",
        refresh = "Обновить список",
        language = "Язык",
        langButton = "Переключить EN",
        info = "Изменения видны локально. Некоторые игры блокируют аксессуары.",
        saved = "Конфиг сохранён",
        loaded = "Конфиг загружен",
        deleted = "Конфиг удалён",
        error = "Ошибка операции",
        noCharacter = "Персонаж не найден",
        applied = "Внешность обновлена"
    }
}

local function T(key)
    return translations[state.language][key] or key
end

-- PRESETS
local presets = {
    Default = {
        Color3.fromRGB(163, 162, 165),
        Color3.fromRGB(163, 162, 165),
        Color3.fromRGB(163, 162, 165)
    },
    Dark = {
        Color3.fromRGB(25, 25, 30),
        Color3.fromRGB(15, 15, 20),
        Color3.fromRGB(35, 35, 40)
    },
    Neon = {
        Color3.fromRGB(0, 220, 255),
        Color3.fromRGB(20, 20, 35),
        Color3.fromRGB(150, 0, 255)
    }
}

-- GUI HELPERS
local function new(class, props, parent)
    local obj = Instance.new(class)
    for k, v in pairs(props or {}) do
        obj[k] = v
    end
    obj.Parent = parent
    return obj
end

local gui = new("ScreenGui", {
    Name = "AllGamesHubV1",
    ResetOnSpawn = false,
    ZIndexBehavior = Enum.ZIndexBehavior.Sibling
}, Player:WaitForChild("PlayerGui"))

local main = new("Frame", {
    Name = "Main",
    Size = UDim2.fromOffset(720, 520),
    Position = UDim2.new(0.5, -360, 0.5, -260),
    BackgroundColor3 = C.Background,
    BorderSizePixel = 0
}, gui)

new("UICorner", {CornerRadius = UDim.new(0, 12)}, main)
new("UIStroke", {Color = C.Cyan, Thickness = 1.3, Transparency = 0.25}, main)

local top = new("Frame", {
    Size = UDim2.new(1, 0, 0, 48),
    BackgroundColor3 = C.Panel,
    BorderSizePixel = 0
}, main)

new("UICorner", {CornerRadius = UDim.new(0, 12)}, top)

local title = new("TextLabel", {
    Position = UDim2.fromOffset(17, 0),
    Size = UDim2.new(1, -130, 1, 0),
    BackgroundTransparency = 1,
    Text = "ALL GAMES HUB  |  V1",
    TextColor3 = C.Cyan,
    TextSize = 17,
    Font = Enum.Font.GothamBold,
    TextXAlignment = Enum.TextXAlignment.Left
}, top)

local closeButton = new("TextButton", {
    Position = UDim2.new(1, -43, 0, 8),
    Size = UDim2.fromOffset(32, 32),
    BackgroundColor3 = C.Red,
    Text = "X",
    TextColor3 = Color3.new(1, 1, 1),
    TextSize = 15,
    Font = Enum.Font.GothamBold,
    BorderSizePixel = 0
}, top)
new("UICorner", {CornerRadius = UDim.new(0, 7)}, closeButton)

local sidebar = new("Frame", {
    Position = UDim2.fromOffset(0, 48),
    Size = UDim2.new(0, 155, 1, -48),
    BackgroundColor3 = C.Panel,
    BorderSizePixel = 0
}, main)

local content = new("Frame", {
    Position = UDim2.fromOffset(155, 48),
    Size = UDim2.new(1, -155, 1, -48),
    BackgroundTransparency = 1
}, main)

local pageScroll
local activePage = "skin"
local statusLabel

local function clearPage()
    if pageScroll then
        pageScroll:Destroy()
    end

    pageScroll = new("ScrollingFrame", {
        Position = UDim2.fromOffset(12, 12),
        Size = UDim2.new(1, -24, 1, -48),
        BackgroundTransparency = 1,
        BorderSizePixel = 0,
        ScrollBarThickness = 4,
        ScrollBarImageColor3 = C.Cyan,
        CanvasSize = UDim2.new(0, 0, 0, 0),
        AutomaticCanvasSize = Enum.AutomaticSize.Y
    }, content)

    new("UIListLayout", {
        Padding = UDim.new(0, 9),
        SortOrder = Enum.SortOrder.LayoutOrder
    }, pageScroll)

    new("UIPadding", {
        PaddingBottom = UDim.new(0, 12),
        PaddingRight = UDim.new(0, 8)
    }, pageScroll)

    if statusLabel then statusLabel:Destroy() end

    statusLabel = new("TextLabel", {
        Position = UDim2.new(0, 12, 1, -30),
        Size = UDim2.new(1, -24, 0, 22),
        BackgroundTransparency = 1,
        Text = "",
        TextColor3 = C.Cyan,
        TextSize = 12,
        Font = Enum.Font.Gotham
    }, content)
end

local function notify(message)
    if statusLabel then
        statusLabel.Text = message
    end
end

local function section(text)
    local label = new("TextLabel", {
        Size = UDim2.new(1, -4, 0, 27),
        BackgroundColor3 = C.Panel2,
        Text = "  " .. text,
        TextColor3 = C.Cyan,
        TextSize = 12,
        Font = Enum.Font.GothamBold,
        TextXAlignment = Enum.TextXAlignment.Left,
        BorderSizePixel = 0
    }, pageScroll)
    new("UICorner", {CornerRadius = UDim.new(0, 6)}, label)
    return label
end

local function makeButton(text, callback)
    local b = new("TextButton", {
        Size = UDim2.new(1, -4, 0, 34),
        BackgroundColor3 = C.Panel2,
        Text = text,
        TextColor3 = C.Text,
        TextSize = 12,
        Font = Enum.Font.GothamSemibold,
        BorderSizePixel = 0,
        AutoButtonColor = true
    }, pageScroll)
    new("UICorner", {CornerRadius = UDim.new(0, 6)}, b)
    b.MouseButton1Click:Connect(callback)
    return b
end

local function makeInput(labelText, value, callback)
    local holder = new("Frame", {
        Size = UDim2.new(1, -4, 0, 57),
        BackgroundTransparency = 1
    }, pageScroll)

    new("TextLabel", {
        Size = UDim2.new(1, 0, 0, 20),
        BackgroundTransparency = 1,
        Text = labelText,
        TextColor3 = C.Muted,
        TextSize = 11,
        Font = Enum.Font.Gotham,
        TextXAlignment = Enum.TextXAlignment.Left
    }, holder)

    local input = new("TextBox", {
        Position = UDim2.fromOffset(0, 22),
        Size = UDim2.new(1, 0, 0, 32),
        BackgroundColor3 = C.Panel2,
        Text = tostring(value or ""),
        PlaceholderText = "ID / comma separated IDs",
        PlaceholderColor3 = C.Muted,
        TextColor3 = C.Text,
        TextSize = 12,
        Font = Enum.Font.Gotham,
        ClearTextOnFocus = false,
        BorderSizePixel = 0
    }, holder)

    new("UICorner", {CornerRadius = UDim.new(0, 6)}, input)

    input.FocusLost:Connect(function()
        callback(input.Text)
    end)

    return input
end

-- ACCESSORY LOADER
local function splitIds(text)
    local result = {}
    for part in string.gmatch(tostring(text or ""), "[^,]+") do
        local id = part:match("%d+")
        if id then
            table.insert(result, id)
        end
    end
    return result
end

local function findAccessory(root)
    if root:IsA("Accessory") then
        return root
    end
    for _, obj in ipairs(root:GetDescendants()) do
        if obj:IsA("Accessory") then
            return obj
        end
    end
    return nil
end

local function loadLocalAccessory(assetId, character)
    if type(game.GetObjects) ~= "function" then
        return false, "GetObjects unavailable"
    end

    local ok, objects = pcall(function()
        return game:GetObjects("rbxassetid://" .. tostring(assetId))
    end)

    if not ok or type(objects) ~= "table" then
        return false, "Asset loading blocked"
    end

    local source
    for _, obj in ipairs(objects) do
        source = findAccessory(obj)
        if source then break end
    end

    if not source then
        for _, obj in ipairs(objects) do
            pcall(function() obj:Destroy() end)
        end
        return false, "Asset is not an Accessory"
    end

    local accessory = source:Clone()

    for _, obj in ipairs(objects) do
        pcall(function() obj:Destroy() end)
    end

    local handle = accessory:FindFirstChild("Handle")
    if not handle or not handle:IsA("BasePart") then
        accessory:Destroy()
        return false, "No Handle"
    end

    local handleAttachment
    for _, obj in ipairs(handle:GetChildren()) do
        if obj:IsA("Attachment") then
            handleAttachment = obj
            break
        end
    end

    if not handleAttachment then
        accessory:Destroy()
        return false, "No Handle Attachment"
    end

    local bodyPart
    local bodyAttachment

    for _, part in ipairs(character:GetDescendants()) do
        if part:IsA("Attachment") and part.Name == handleAttachment.Name then
            if part.Parent and part.Parent:IsA("BasePart") then
                bodyAttachment = part
                bodyPart = part.Parent
                break
            end
        end
    end

    if not bodyPart or not bodyAttachment then
        accessory:Destroy()
        return false, "Matching body attachment not found"
    end

    accessory.Name = "AGH_LocalAccessory"
    accessory.Parent = character

    handle.Anchored = false
    handle.CanCollide = false
    handle.CanTouch = false
    handle.CanQuery = false
    handle.Massless = true

    for _, part in ipairs(accessory:GetDescendants()) do
        if part:IsA("BasePart") then
            part.Anchored = false
            part.CanCollide = false
            part.CanTouch = false
            part.CanQuery = false
            part.Massless = true
        end
    end

    handle.CFrame = bodyAttachment.WorldCFrame * handleAttachment.CFrame:Inverse()

    local weld = Instance.new("WeldConstraint")
    weld.Name = "AGH_LocalWeld"
    weld.Part0 = bodyPart
    weld.Part1 = handle
    weld.Parent = handle

    return true
end

local function removeLocalAccessories(character)
    for _, obj in ipairs(character:GetChildren()) do
        if obj:IsA("Accessory") and obj.Name == "AGH_LocalAccessory" then
            obj:Destroy()
        end
    end
end

-- CLOTHING AND COLORS
local function applyClothing(character)
    local shirtId = tostring(state.shirtId or ""):match("%d+")
    local pantsId = tostring(state.pantsId or ""):match("%d+")

    if shirtId then
        local shirt = character:FindFirstChildOfClass("Shirt")
        if not shirt then
            shirt = Instance.new("Shirt")
            shirt.Parent = character
        end
        shirt.ShirtTemplate = "rbxassetid://" .. shirtId
    end

    if pantsId then
        local pants = character:FindFirstChildOfClass("Pants")
        if not pants then
            pants = Instance.new("Pants")
            pants.Parent = character
        end
        pants.PantsTemplate = "rbxassetid://" .. pantsId
    end
end

local function applyPreset(character)
    local colors = presets[state.preset]
    if not colors then return end

    for _, part in ipairs(character:GetChildren()) do
        if part:IsA("BasePart") then
            if part.Name == "Head" then
                part.Color = colors[1]
            elseif part.Name:find("Arm") or part.Name:find("Hand") then
                part.Color = colors[2]
            elseif part.Name:find("Leg") or part.Name:find("Foot") then
                part.Color = colors[3]
            end
        end
    end
end

-- APPLY ALL
local applying = false

local function applyAppearance()
    if applying then return end
    applying = true

    local character = Player.Character
    if not character then
        applying = false
        notify(T("noCharacter"))
        return
    end

    removeLocalAccessories(character)
    applyClothing(character)
    applyPreset(character)

    local loaded = 0
    local failed = 0

    for _, field in ipairs(accessoryFields) do
        local ids = splitIds(state[field[2]])

        for _, id in ipairs(ids) do
            local ok = loadLocalAccessory(id, character)
            if ok then
                loaded = loaded + 1
            else
                failed = failed + 1
            end
        end
    end

    applying = false
    notify(T("applied") .. " | 3D: " .. loaded .. " | Failed: " .. failed)
end

-- CONFIGS
local function safeConfigName(name)
    name = tostring(name or ""):gsub("[^%w_%-]", "_")
    return name:sub(1, 32)
end

local function configPath(name)
    return CONFIG_DIR .. "/" .. safeConfigName(name) .. ".json"
end

local function saveConfig(name)
    name = safeConfigName(name)
    if name == "" then return false end

    local data = {}
    for key, value in pairs(state) do
        data[key] = value
    end

    local encoded = HttpService:JSONEncode(data)
    local ok = fs("writefile", configPath(name), encoded)
    return ok ~= nil
end

local function loadConfig(name)
    name = safeConfigName(name)
    if name == "" then return false end

    local raw = fs("readfile", configPath(name))
    if type(raw) ~= "string" then return false end

    local ok, data = pcall(function()
        return HttpService:JSONDecode(raw)
    end)

    if not ok or type(data) ~= "table" then
        return false
    end

    for key in pairs(state) do
        if data[key] ~= nil then
            state[key] = tostring(data[key])
        end
    end

    return true
end

local function deleteConfig(name)
    name = safeConfigName(name)
    if name == "" then return false end

    local ok = fs("delfile", configPath(name))
    return ok ~= nil
end

local function listConfigs()
    local files = fs("listfiles", CONFIG_DIR)
    local result = {}

    if type(files) == "table" then
        for _, path in ipairs(files) do
            local name = tostring(path):match("([^/\\]+)%.json$")
            if name then
                table.insert(result, name)
            end
        end
    end

    table.sort(result)
    return result
end

-- PAGE RENDERING
local function renderSkin()
    clearPage()

    section(T("preset"))

    local presetNames = {
        {"Default", "default"},
        {"Dark", "dark"},
        {"Neon", "neon"}
    }

    for _, item in ipairs(presetNames) do
        local presetName = item[1]
        makeButton(T(item[2]), function()
            state.preset = presetName
            applyAppearance()
        end)
    end

    section(T("clothing"))

    makeInput(T("shirt"), state.shirtId, function(v)
        state.shirtId = v
    end)

    makeInput(T("pants"), state.pantsId, function(v)
        state.pantsId = v
    end)

    section(T("accessories") .. "  |  comma separated IDs")

    local labels = {
        hatIds = "hats",
        hairIds = "hair",
        faceAccessoryIds = "face",
        neckAccessoryIds = "neck",
        shoulderAccessoryIds = "shoulder",
        frontAccessoryIds = "front",
        backAccessoryIds = "back",
        waistAccessoryIds = "waist"
    }

    for _, field in ipairs(accessoryFields) do
        local stateKey = field[2]
        makeInput(T(labels[stateKey]), state[stateKey], function(v)
            state[stateKey] = v
        end)
    end

    makeButton(T("apply"), applyAppearance)
end

local configNameInput

local function renderConfigs()
    clearPage()

    section(T("configs"))

    configNameInput = makeInput(T("configName"), "", function(v)
        -- Name is read directly from the TextBox when buttons are pressed.
    end)

    local function getName()
        return configNameInput and configNameInput.Text or ""
    end

    makeButton(T("save"), function()
        if saveConfig(getName()) then
            notify(T("saved"))
        else
            notify(T("error"))
        end
    end)

    makeButton(T("load"), function()
        if loadConfig(getName()) then
            notify(T("loaded"))
            renderSkin()
            applyAppearance()
        else
            notify(T("error"))
        end
    end)

    makeButton(T("delete"), function()
        if deleteConfig(getName()) then
            notify(T("deleted"))
        else
            notify(T("error"))
        end
    end)

    section("AVAILABLE CONFIGS")

    makeButton(T("refresh"), function()
        renderConfigs()
    end)

    for _, name in ipairs(listConfigs()) do
        makeButton(name, function()
            if loadConfig(name) then
                notify(T("loaded") .. ": " .. name)
                renderSkin()
                applyAppearance()
            else
                notify(T("error"))
            end
        end)
    end
end

local function renderSettings()
    clearPage()

    section(T("settings"))

    makeButton(T("langButton"), function()
        state.language = state.language == "EN" and "RU" or "EN"
        renderPage()
    end)

    makeButton("Right Shift - Show / Hide", function()
        notify("Right Shift")
    end)

    section("INFO")

    local info = new("TextLabel", {
        Size = UDim2.new(1, -4, 0, 70),
        BackgroundColor3 = C.Panel2,
        Text = T("info"),
        TextColor3 = C.Muted,
        TextSize = 12,
        TextWrapped = true,
        Font = Enum.Font.Gotham,
        BorderSizePixel = 0
    }, pageScroll)

    new("UICorner", {CornerRadius = UDim.new(0, 6)}, info)
end

function renderPage()
    if activePage == "skin" then
        renderSkin()
    elseif activePage == "configs" then
        renderConfigs()
    elseif activePage == "settings" then
        renderSettings()
    end
end

-- SIDEBAR
local function navButton(text, y, page)
    local b = new("TextButton", {
        Position = UDim2.fromOffset(9, y),
        Size = UDim2.new(1, -18, 0, 38),
        BackgroundColor3 = C.Panel2,
        Text = text,
        TextColor3 = C.Text,
        TextSize = 12,
        Font = Enum.Font.GothamSemibold,
        BorderSizePixel = 0
    }, sidebar)

    new("UICorner", {CornerRadius = UDim.new(0, 7)}, b)

    b.MouseButton1Click:Connect(function()
        activePage = page
        renderPage()
    end)

    return b
end

navButton(T("skin"), 18, "skin")
navButton(T("configs"), 65, "configs")
navButton(T("settings"), 112, "settings")

-- DRAG WINDOW
local dragging = false
local dragStart
local startPosition

top.InputBegan:Connect(function(input)
    if input.UserInputType == Enum.UserInputType.MouseButton1 then
        dragging = true
        dragStart = input.Position
        startPosition = main.Position
    end
end)

UIS.InputChanged:Connect(function(input)
    if dragging and input.UserInputType == Enum.UserInputType.MouseMovement then
        local delta = input.Position - dragStart
        main.Position = UDim2.new(
            startPosition.X.Scale,
            startPosition.X.Offset + delta.X,
            startPosition.Y.Scale,
            startPosition.Y.Offset + delta.Y
        )
    end
end)

UIS.InputEnded:Connect(function(input)
    if input.UserInputType == Enum.UserInputType.MouseButton1 then
        dragging = false
    end
end)

-- CLOSE / TOGGLE
closeButton.MouseButton1Click:Connect(function()
    gui:Destroy()
end)

UIS.InputBegan:Connect(function(input, processed)
    if processed then return end

    if input.KeyCode == Enum.KeyCode.RightShift then
        main.Visible = not main.Visible
    end
end)

-- RESPAWN SUPPORT
Player.CharacterAdded:Connect(function()
    task.wait(1.5)
    if gui and gui.Parent then
        applyAppearance()
    end
end)

-- START
renderPage()

print("[ALL GAMES HUB V1] Loaded")
print("[ALL GAMES HUB V1] Right Shift - Show / Hide")
